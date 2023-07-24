<#import "function.ftl" as func>
<resources xmlns="http://www.redxun.cn/sqlgen"
xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
xsi:schemaLocation="http://www.redxun.cn/sqlgen sqlgen.xsd"
filePath="d:\init.sql" >

<#list models as model>

<resource>
    <sql>SELECT * FROM ${model.tableName}</sql>
    <template><![CDATA[<#noparse ><#setting number_format="#"></#noparse>INSERT INTO ${model.tableName}(<#list model.columnList as col><#if col_has_next>${col.columnName},<#else>${col.columnName}</#if></#list>)
        values(<#list model.columnList as col><#if col_has_next>${func.getField(col)},<#else>${func.getField(col)}</#if></#list>);
        ]]>
    </template>
</resource>
</#list>

</resources>