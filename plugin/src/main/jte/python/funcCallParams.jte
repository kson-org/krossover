@import org.kson.krossover.KotlinFunctionParam
@import org.kson.krossover.codegen.IdentHelper
@import org.kson.krossover.codegen.IndentedContent
@import org.kson.krossover.codegen.PublicApi
@import org.kson.krossover.codegen.PythonHelper
@import java.util.List

@param PublicApi publicApi
@param List<KotlinFunctionParam> functionParams
<%-------%>
@if(functionParams.isEmpty()) 
[]
@else
[
${new IndentedContent(@`
@for(var p : functionParams)
${PythonHelper.castParam(publicApi, IdentHelper.snakeCase(p))},
@endfor
`)}
]
@endif
