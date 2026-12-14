package io.karandash.patterns

import com.rinekri.pomskykt.Expr
import com.rinekri.pomskykt.diagnose.Severity
import com.rinekri.pomskykt.options.CompileOptions
import com.rinekri.pomskykt.options.RegexFlavor

/**
 * Pomsky compiler backed by the `pomsky-kt` KMP library.
 *
 * Compiles Pomsky DSL expressions directly via [Expr.parseAndCompile]
 * with the Java regex flavor.
 */
internal class KmpPomskyCompiler : PomskyCompiler {
    override fun compile(expression: String): PomskyResult {
        val (regex, diagnostics, _) = Expr.parseAndCompile(
            expression,
            CompileOptions(flavor = RegexFlavor.Java),
        )
        val warnings = diagnostics
            .filter { it.severity == Severity.Warning }
            .map { it.msg }
        val error = diagnostics
            .firstOrNull { it.severity == Severity.Error }
            ?.let { diag -> if (diag.help != null) "${diag.msg} (${diag.help})" else diag.msg }
        return PomskyResult(
            regex = regex,
            error = error,
            warnings = warnings,
        )
    }
}
