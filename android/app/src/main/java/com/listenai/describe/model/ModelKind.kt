package com.listenai.describe.model

/**
 * Catalog of vision-language models the user can pick between in the
 * Settings → Model toggle. One entry per (model architecture, size,
 * quant) tuple. Adding a new model means: add an entry here, add the
 * matching chat-template branch in describe_jni.cpp, ensure the
 * GGUFs are reachable at the URLs below.
 *
 * Per-model fields:
 *   - displayName: shown in the toggle ("Detailed" / "Fast")
 *   - sizeLabel: shown next to displayName ("~1.9 GB" / "~640 MB")
 *   - mmprojUrl/textUrl: GGUFs to download on first use of this model
 *   - mmprojFileName/textFileName: local filenames under context.filesDir
 *   - expectedMin/MaxBytes: sanity-check thresholds so a partial download
 *     doesn't pass the "files are present" check
 *   - chatTemplate: hands off to describe_jni's prompt-format branch
 *
 * Each model owns its own GgufModelDownloader instance (keyed by kind),
 * so the user can have Moondream2 cached while downloading SmolVLM2 in
 * the background without one overwriting the other.
 */
enum class ModelKind(
    val displayName: String,
    val sizeLabel: String,
    val mmprojUrl: String,
    val mmprojFileName: String,
    val expectedMmprojMinBytes: Long,
    val expectedMmprojMaxBytes: Long,
    val textUrl: String,
    val textFileName: String,
    val expectedTextMinBytes: Long,
    val expectedTextMaxBytes: Long,
    val estimatedTotalMb: Int,
    val chatTemplate: String,   // passed to native; describe_jni branches on it
    /**
     * llama context size. Moondream2 naturally produces ~729 vision
     * tokens + a few hundred decode tokens, so 2048 is plenty —
     * bumping to 4096 doubles the KV cache and caused a ~75 % prefill
     * regression on Samsung S22 (RAM-constrained 8 GB). SmolVLM2's
     * image-splitting can multiply vision tokens; it needs 4096.
     * Per-kind so each model gets its right-sized cache.
     */
    val nCtx: Int,
    /**
     * SHA-256 of the mmproj file as published. After download, the
     * worker hashes the on-disk file and compares; on mismatch, the
     * file is deleted and the download fails with a clear "corrupted,
     * retry" message rather than silently handing llama.cpp a junk
     * file (which previously surfaced as a confusing native crash on
     * one tester's Samsung).
     */
    val mmprojSha256: String,
    val textSha256: String,
) {
    MOONDREAM2(
        displayName = "Detailed",
        sizeLabel = "~1.9 GB",
        mmprojUrl =
            "https://github.com/tsushanth/ReadAloudDescribe/releases/download/v0.1.0-models/moondream2-mmproj-f16.gguf",
        mmprojFileName = "moondream2-mmproj-f16.gguf",
        expectedMmprojMinBytes = 800L * 1024 * 1024,
        expectedMmprojMaxBytes = 1200L * 1024 * 1024,
        textUrl =
            "https://github.com/tsushanth/ReadAloudDescribe/releases/download/v0.1.0-models/moondream2-text-model-Q5_K_M.gguf",
        textFileName = "moondream2-text-model-Q5_K_M.gguf",
        expectedTextMinBytes = 900L * 1024 * 1024,
        expectedTextMaxBytes = 1200L * 1024 * 1024,
        estimatedTotalMb = 1860,
        chatTemplate = "vicuna",
        nCtx = 2048,
        mmprojSha256 = "4cc1cb3660d87ff56432ebeb7884ad35d67c48c7b9f6b2856f305e39c38eed8f",
        textSha256 = "cbbe68f995ae12e3f804820de3905fd2cdbf67be6f6799d030699d967ea4167e",
    ),

    SMOLVLM2_500M(
        displayName = "Fast",
        sizeLabel = "~640 MB",
        mmprojUrl =
            "https://huggingface.co/ggml-org/SmolVLM2-500M-Video-Instruct-GGUF/resolve/main/mmproj-SmolVLM2-500M-Video-Instruct-f16.gguf?download=true",
        mmprojFileName = "smolvlm2-500m-mmproj-f16.gguf",
        expectedMmprojMinBytes = 150L * 1024 * 1024,
        expectedMmprojMaxBytes = 300L * 1024 * 1024,
        textUrl =
            "https://huggingface.co/ggml-org/SmolVLM2-500M-Video-Instruct-GGUF/resolve/main/SmolVLM2-500M-Video-Instruct-Q8_0.gguf?download=true",
        textFileName = "smolvlm2-500m-text-Q8_0.gguf",
        expectedTextMinBytes = 350L * 1024 * 1024,
        expectedTextMaxBytes = 600L * 1024 * 1024,
        estimatedTotalMb = 640,
        chatTemplate = "smolvlm",
        nCtx = 4096,
        mmprojSha256 = "b5dc8ebe7cbeab66a5369693960a52515d7824f13d4063ceca78431f2a6b59b0",
        textSha256 = "6f67b8036b2469fcd71728702720c6b51aebd759b78137a8120733b4d66438bc",
    );

    /**
     * Spoken label for the model picker row. Screen readers say "~" as
     * "tilde", so the size is written out ("Fast model, about 640 MB
     * download"). Set as the row's contentDescription so the focusable
     * node itself carries the label instead of relying on the reader to
     * gather it from child nodes.
     */
    val accessibilityLabel: String
        get() = "$displayName model, about ${sizeLabel.removePrefix("~")} download"

    companion object {
        // Fresh installs (and resets — see Warren's report of "the old one"
        // taking ~2 minutes per image after a device reset) previously
        // defaulted to Moondream2 ("Detailed", ~53s p50, worse on
        // lower-end hardware). For a screen-reader user waiting on audio
        // feedback, speed matters more than detail by default — "Fast"
        // (SmolVLM2, ~8s) is the better first-run experience. Detailed
        // stays one settings toggle away for anyone who wants it.
        val DEFAULT = SMOLVLM2_500M

        fun fromName(name: String?): ModelKind =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
