package com.github.yyhh73144max.codetally.domain.analyzer

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * [RustAnalyzer] 的行分类与函数声明识别测试（纯 JUnit，不启动 IDE）。
 */
class RustAnalyzerTest {
    /** 被测分析器。 */
    private val analyzer = RustAnalyzer()

    /** 验证 `impl`/`trait` 方法、泛型、async/unsafe/extern 函数都计入，而函数指针类型、闭包与注释中的 `fn` 不计入。 */
    @Test
    fun countsFunctionDeclarations() {
        val source = """
            |// 注释中的 fn fake() {}
            |/// 文档注释里的 fn also_fake() {}
            |use std::fmt;
            |
            |pub struct Widget { value: i32 }
            |
            |impl Widget {
            |    pub fn new(value: i32) -> Self { Self { value } }
            |    fn get(&self) -> i32 { self.value }
            |    async fn load<T: Clone>(x: T) -> T { x }
            |    unsafe fn raw(p: *const i32) -> i32 { *p }
            |}
            |
            |trait Shape {
            |    fn area(&self) -> f64;
            |    fn name(&self) -> String { String::from("shape") }
            |}
            |
            |extern "C" fn callback(x: i32) -> i32 { x }
            |
            |const FN_PTR: fn(i32) -> i32 = callback;
            |
            |fn main() {
            |    let closure = |x: i32| x + 1;
            |    println!("{}", closure(1));
            |}
        """.trimMargin()
        // new、get、load、raw、area、name、callback、main；FN_PTR 的类型 fn(i32) 与闭包不算。
        assertEquals(8, analyzer.analyze(source).functionCount)
    }

    /** 验证生命周期 `'a` 不会被当作字符字面量把后续代码吞掉，字符字面量本身也不影响计数。 */
    @Test
    fun lifetimesDoNotSwallowCode() {
        val source = """
            |fn pick<'a, 'b>(x: &'a str, y: &'b str) -> &'a str {
            |    if x.len() > y.len() { x } else { x }
            |}
            |
            |fn chars() -> (char, char, char) {
            |    ('a', '\'', '中')
            |}
            |
            |'outer: loop {
            |    break 'outer;
            |}
        """.trimMargin()
        assertEquals(2, analyzer.analyze(source).functionCount)
    }

    /** 验证原始字符串（含多层 `#` 与字节串）与嵌套块注释不会贡献函数，也不破坏行分类。 */
    @Test
    fun rawStringsAndNestedComments() {
        val source = """
            |static SQL: &str = r#"
            |    fn fake_in_raw() { }
            |    "quoted" // not a comment
            |"#;
            |
            |static BYTES: &[u8] = br##"fn fake_in_bytes() {}"##;
            |
            |/* 外层
            |   /* 内层 fn fake_in_comment() {} */
            |   fn still_comment() {}
            |*/
            |fn real() {
            |    let s = b"fn fake_in_byte_string() {}";
            |    let c = c"fn fake_in_c_string() {}";
            |    println!("{s} {c}");
            |}
        """.trimMargin()
        val result = analyzer.analyze(source)
        assertEquals(1, result.functionCount)
        // 第 8–11 行是嵌套块注释，第 2、3 行是原始字符串内容（计为代码行）。
        assertEquals(4, result.commentLines)
        assertEquals(10, result.codeLines)
        assertEquals(2, result.blankLines)
    }

    /** 验证空行、行内注释与跨行原始字符串的行分类口径与其它语言一致。 */
    @Test
    fun classifiesLines() {
        val source = "fn a() {}\n\n// 只有注释\nfn b() { /* 行尾注释 */ }\nlet s = r\"line1\nline2\";\n"
        val result = analyzer.analyze(source)
        assertEquals(6, result.totalLines)
        assertEquals(4, result.codeLines)
        assertEquals(1, result.commentLines)
        assertEquals(1, result.blankLines)
        assertEquals(2, result.functionCount)
    }
}
