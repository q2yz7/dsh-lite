package com.dshlite.net

/** 安全四则运算：递归下降，不 eval、不反射，带输入预算。 */
object Calc {
    fun eval(src: String): String {
        if (src.length > 128) throw IllegalArgumentException("表达式太长")
        val p = Parser(src)
        val v = p.expr()
        p.skip()
        if (p.i != src.length) throw IllegalArgumentException("多余字符：" + src.substring(p.i))
        if (v.isNaN() || v.isInfinite()) throw IllegalArgumentException("结果无效")
        return if (v == Math.floor(v) && Math.abs(v) < 1e15) v.toLong().toString() else v.toString()
    }

    private class Parser(val s: String) {
        var i = 0
        var ops = 0
        fun skip() { while (i < s.length && s[i].isWhitespace()) i++ }
        fun peek(): Char? { skip(); return if (i < s.length) s[i] else null }
        fun expr(): Double {
            var v = term()
            while (true) {
                when (peek()) {
                    '+' -> { i++; ops++; check(); v += term() }
                    '-' -> { i++; ops++; check(); v -= term() }
                    else -> return v
                }
            }
        }
        fun term(): Double {
            var v = factor()
            while (true) {
                when (peek()) {
                    '*' -> { i++; ops++; check(); v *= factor() }
                    '/' -> { i++; ops++; check(); val d = factor(); if (d == 0.0) throw IllegalArgumentException("除以 0"); v /= d }
                    '%' -> { i++; ops++; check(); val d = factor(); if (d == 0.0) throw IllegalArgumentException("除以 0"); v %= d }
                    else -> return v
                }
            }
        }
        fun factor(): Double {
            skip()
            if (i >= s.length) throw IllegalArgumentException("表达式不完整")
            var neg = false
            while (peek() == '-') { neg = !neg; i++; skip() }
            val v = primary()
            return if (neg) -v else v
        }
        fun primary(): Double {
            skip()
            if (i < s.length && s[i] == '(') {
                i++
                val v = expr()
                skip()
                if (i >= s.length || s[i] != ')') throw IllegalArgumentException("括号不匹配")
                i++
                return v
            }
            val start = i
            while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
            if (start == i) throw IllegalArgumentException("这里需要一个数字")
            return s.substring(start, i).toDoubleOrNull() ?: throw IllegalArgumentException("数字格式错误")
        }
        fun check() { if (ops > 256) throw IllegalArgumentException("运算符太多"); if (i > 128) throw IllegalArgumentException("表达式太长") }
    }
}
