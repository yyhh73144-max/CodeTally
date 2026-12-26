package com.github.yyhh73144max.codetally.domain.analyzer

import com.github.yyhh73144max.codetally.domain.model.LanguageKind
import com.github.yyhh73144max.codetally.domain.model.LineFunctionCounts

/**
 * Rust（`.rs`）分析器。
 *
 * 函数识别规则（词法启发式）：`fn` 是硬关键字，其后紧跟名称（含泛型 `<`）即计为一个函数，
 * 覆盖顶层函数、`impl`/`trait` 方法、`async`/`unsafe`/`const`/`extern "C"` 函数与宏内的函数定义；
 * trait 中无函数体的声明、泛型函数同样计入。函数指针类型 `fn(i32) -> i32`、闭包与函数调用不计入，
 * 因为类型位置上的 `fn` 后面直接跟 `(` 而没有名称。
 *
 * 已知偏差：`macro_rules!` 中拼接出的函数按字面出现次数计数；`fn` 出现在宏参数中时可能被计入。
 */
class RustAnalyzer : LanguageAnalyzer {
    /** 固定为 Rust。 */
    override val language: LanguageKind = LanguageKind.RUST

    /** Rust 词法：可嵌套块注释、原始字符串 `r#"..."#`、生命周期与字符字面量区分。 */
    private val scanner = CStyleScanner(
        CStyleSyntax(
            nestedBlockComments = true,
            rustRawStrings = true,
            rustLifetimes = true,
        ),
    )

    /** 扫描文本后统计 `fn` 声明。 */
    override fun analyze(text: CharSequence): LineFunctionCounts {
        val scan = scanner.scan(text)
        return LineFunctionCounts(
            totalLines = scan.totalLines,
            codeLines = scan.codeLines,
            commentLines = scan.commentLines,
            blankLines = scan.blankLines,
            functionCount = countFunctions(scan.tokens),
        )
    }

    /**
     * 统计函数声明数。
     *
     * @param tokens 去除注释与字符串内容后的记号序列。
     * @return 函数声明数量。
     */
    private fun countFunctions(tokens: List<Token>): Int {
        var count = 0
        for ((index, token) in tokens.withIndex()) {
            if (!token.isIdent("fn")) continue
            // 函数指针类型 `fn(i32) -> i32` 与 `dyn Fn()` 一样没有函数名，不计入。
            if (tokens.getOrNull(index + 1)?.type == TokenType.IDENT) count++
        }
        return count
    }
}
