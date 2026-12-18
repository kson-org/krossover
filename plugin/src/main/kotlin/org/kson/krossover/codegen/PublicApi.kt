package org.kson.krossover.codegen

import org.kson.krossover.ClassName
import org.kson.krossover.KotlinClass
import org.kson.krossover.KotlinEnum
import org.kson.krossover.gradle.ReturnTypeMapping

class PublicApi(
    val classes: HashMap<ClassName, KotlinClass>,
    val topologicallySortedClasses: List<ClassName>,
    val sealedSubclasses: Set<ClassName>,
    val enums: HashMap<ClassName, KotlinEnum>,
    val nestedClasses: HashMap<ClassName, ArrayList<ClassName>>,
    val classHierarchy: ClassHierarchy,
    val libName: String,
    val rustConfig: RustConfig,
)

class RustConfig(
    val jniSysModule: String,
    val returnTypeMappings: Map<ClassName, ReturnTypeMapping>,
)
