@import org.kson.krossover.KotlinFunctionParam
@import org.kson.krossover.codegen.IdentHelper
@import org.kson.krossover.codegen.PublicApi
@import org.kson.krossover.codegen.RustHelper
@import java.util.List

@param List<KotlinFunctionParam> funcParams
<%-------%>
@for(var param : funcParams)
${IdentHelper.snakeCase(param.getName())}: ${RustHelper.paramType(param.getType())},
@endfor