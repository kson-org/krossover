@import org.kson.krossover.KotlinFunctionParam
@import org.kson.krossover.codegen.IdentHelper
@import org.kson.krossover.codegen.RustHelper
@import java.util.List

@param List<KotlinFunctionParam> functionParams
<%-------%>
@for(var p : functionParams)
${RustHelper.castParamToObject( IdentHelper.snakeCase(p))}
@endfor
