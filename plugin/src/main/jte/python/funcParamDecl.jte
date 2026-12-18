@import org.kson.krossover.KotlinFunctionParam
@import org.kson.krossover.codegen.IdentHelper
@import org.kson.krossover.codegen.PythonHelper
@import java.util.List

@param List<KotlinFunctionParam> funcParams
<%-------%>
@for(var param : funcParams)
${@`    ${IdentHelper.snakeCase(param.getName())}: ${PythonHelper.typeAnnotation(param.getType())},`}
@endfor