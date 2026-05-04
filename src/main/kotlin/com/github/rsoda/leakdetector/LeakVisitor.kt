package com.github.rsoda.leakdetector

import com.goide.psi.*
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.util.parentOfType

class LeakVisitor(private val holder: ProblemsHolder) : GoVisitor() {

    override fun visitGoStatement(stmt: GoGoStatement) {
        if (!hasCancellationSignal(stmt) && !hasPrecedingWaitGroupAdd(stmt) && !hasStopChannel(stmt)) {
            holder.registerProblem(
                stmt,
                "Goroutine may leak: no context, WaitGroup, or done channel found",
                ProblemHighlightType.WARNING
            )
        }
    }

    private fun hasCancellationSignal(stmt: GoGoStatement): Boolean {
        val parentFunc = stmt.parentOfType<GoFunctionDeclaration>()
        val hasContextParameter = parentFunc?.signature?.parameters
            ?.parameterDeclarationList
            ?.any { declaration ->
                declaration.type?.text == "context.Context" ||
                    declaration.paramDefinitionList.any { it.name == "ctx" }
            }
            ?: false

        return hasContextParameter || stmt.expression?.text?.contains(CTX_REFERENCE) == true
    }

    private fun hasPrecedingWaitGroupAdd(stmt: GoGoStatement): Boolean {
        val block = stmt.parentOfType<GoBlock>() ?: return false
        return block.statementList
            .takeWhile { it != stmt }
            .any { WAIT_GROUP_ADD.containsMatchIn(it.text) }
    }

    private fun hasStopChannel(stmt: GoGoStatement): Boolean {
        val block = stmt.parentOfType<GoBlock>() ?: return false
        return block.statementList
            .takeWhile { it != stmt }
            .any { statement ->
                PsiTreeUtil.findChildrenOfType(statement, GoShortVarDeclaration::class.java)
                    .any { decl ->
                        decl.expressionList.any { it.text.contains("make(chan") } &&
                            decl.varDefinitionList.any { definition ->
                                definition.name?.let(STOP_CHANNEL_NAME::containsMatchIn) == true
                            }
                    }
            }
    }

    private companion object {
        val CTX_REFERENCE = Regex("""\bctx\b""")
        val WAIT_GROUP_ADD = Regex("""\b\w+\.Add\s*\(""")
        val STOP_CHANNEL_NAME = Regex("""(?i)(done|stop|quit)""")
    }
}
