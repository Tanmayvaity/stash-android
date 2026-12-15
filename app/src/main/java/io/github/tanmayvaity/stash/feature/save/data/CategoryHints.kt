package io.github.tanmayvaity.stash.feature.save.data

/**
 * Built-in hints for common category names: sites that usually belong there and words that
 * point to it. A category gets hints when its name (or an alias) matches, so renamed or new
 * categories simply rely on their own name as a keyword.
 */
internal object CategoryHints {
    data class Hint(val aliases: Set<String>, val domains: Set<String>, val words: Set<String>)

    private val hints = listOf(
        Hint(
            aliases = setOf("dev", "development", "code", "programming", "engineering", "tech"),
            domains = setOf(
                "github.com", "gitlab.com", "bitbucket.org", "stackoverflow.com", "stackexchange.com",
                "dev.to", "developer.android.com", "developer.mozilla.org", "docs.python.org",
                "kotlinlang.org", "rust-lang.org", "go.dev", "npmjs.com", "pypi.org", "crates.io",
                "news.ycombinator.com", "hashnode.dev", "martinfowler.com",
            ),
            words = setOf(
                "code", "coding", "programming", "developer", "software", "api", "library", "framework",
                "kotlin", "java", "rust", "python", "javascript", "typescript", "golang", "swift", "android",
                "compiler", "database", "databases", "sql", "backend", "frontend", "git", "linux", "kubernetes",
                "docker", "algorithm", "allocator", "memory", "debugging", "refactoring", "testing",
                "key-value", "consensus", "raft", "distributed",
            ),
        ),
        Hint(
            aliases = setOf("ai", "ml", "machine learning", "artificial intelligence"),
            domains = setOf(
                "huggingface.co", "openai.com", "anthropic.com", "claude.ai", "deepmind.google",
                "ai.google", "arxiv.org", "paperswithcode.com", "kaggle.com", "ollama.com",
            ),
            words = setOf(
                "ai", "llm", "llms", "gpt", "claude", "gemini", "transformer", "transformers", "attention",
                "inference", "neural", "model", "models", "embedding", "embeddings", "agent", "agents",
                "machine learning", "deep learning", "diffusion", "prompt", "fine-tuning", "quantization",
                "decoding", "rag", "kv-cache",
            ),
        ),
        Hint(
            aliases = setOf("design", "ux", "ui"),
            domains = setOf(
                "dribbble.com", "behance.net", "figma.com", "uxdesign.cc", "smashingmagazine.com",
                "m3.material.io", "material.io", "nngroup.com", "awwwards.com",
            ),
            words = setOf(
                "design", "designing", "ux", "ui", "typography", "font", "fonts", "color", "colour", "layout",
                "figma", "prototype", "usability", "accessibility", "illustration", "icons", "empty states",
            ),
        ),
        Hint(
            aliases = setOf("videos", "video", "watch"),
            domains = setOf("youtube.com", "youtu.be", "vimeo.com", "twitch.tv", "netflix.com", "dailymotion.com"),
            words = setOf("video", "watch", "episode", "trailer", "livestream", "podcast", "talk", "explained"),
        ),
        Hint(
            aliases = setOf("reading", "read", "articles", "read later", "books"),
            domains = setOf(
                "medium.com", "substack.com", "nytimes.com", "theguardian.com", "theatlantic.com",
                "newyorker.com", "aeon.co", "longreads.com", "goodreads.com", "wikipedia.org",
            ),
            words = setOf("essay", "read", "reading", "journal", "book", "books", "novel", "story", "newsletter", "opinion"),
        ),
        Hint(
            aliases = setOf("shopping", "shop", "wishlist", "buy"),
            domains = setOf(
                "amazon.com", "amazon.in", "amazon.co.uk", "flipkart.com", "ebay.com", "etsy.com",
                "myntra.com", "walmart.com", "bestbuy.com", "aliexpress.com", "ikea.com",
            ),
            words = setOf("buy", "price", "deal", "deals", "sale", "discount", "keyboard", "headphones", "shop", "order"),
        ),
    )

    fun forCategory(name: String): Hint? {
        val key = name.trim().lowercase()
        return hints.firstOrNull { key in it.aliases }
    }
}
