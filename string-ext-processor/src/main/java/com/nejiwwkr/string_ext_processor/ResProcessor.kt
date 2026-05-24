package com.nejiwwkr.string_ext_processor

import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import java.io.OutputStreamWriter

class ResProcessor(
    private val environment: SymbolProcessorEnvironment
) : SymbolProcessor {
    private var generated = false
    private val logger = environment.logger

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val rClassFqn = environment.options["resExt.rClass"]
        if (rClassFqn.isNullOrBlank()) {
            logger.error("""
                Required argument 'resExt.rClass' is missing!
                Please add it in your build.gradle:
                ksp {
                    arg("resExt.rClass", "your.package.name.R")
                }
            """.trimIndent())
            return emptyList()
        }
        logger.info("=== ResProcessor started ===")

        if (generated) {
            logger.info("Already generated, skip")
            return emptyList()
        }

        val rClass = resolver.getClassDeclarationByName(
            resolver.getKSNameFromString(rClassFqn)
        )

        rClass?.let { cls ->
            cls.declarations
                .filterIsInstance<KSClassDeclaration>()
                .singleOrNull { it.simpleName.asString() == "string" }
                ?.let { stringCls ->
                    logger.info("Found R.string in ${rClass.packageName.asString()}")
                    processStringClass(stringCls, rClass.packageName.asString())
                    generated = true // 标记已生成
                }
        }

        logger.info("=== ResProcessor finished ===")
        return emptyList()
    }

    private fun processStringClass(
        stringClass: KSClassDeclaration,
        packageName: String
    ) {
        val properties = stringClass.declarations
            .filterIsInstance<KSPropertyDeclaration>()
            .toList()

        if (properties.isEmpty()) return

        val fileName = "RStringExtensions"
        val file = environment.codeGenerator.createNewFile(
            Dependencies(false),  // 无增量锚点，先跑通
            packageName,
            fileName
        )

        OutputStreamWriter(file).use { w ->
            w.write("@file:Generated(value = [\"com.nejiwwkr.string_ext_processor.ResProcessor\"])\n")
            w.write("package $packageName\n\n")
            w.write("import android.content.Context\n")
            w.write("import javax.annotation.processing.Generated\n\n")

            properties.forEach { prop ->
                val resName = prop.simpleName.asString()
                w.write(
                    """
                    inline val Context.${resName.uppercase()}: String get() = getString(R.string.$resName)
                    
                """.trimIndent()
                )
            }
        }
        logger.info("Generated $fileName.kt with ${properties.size} extensions")
    }

    override fun finish() = logger.info("ResProcessor completed")
}

class ResProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor = ResProcessor(environment)
}