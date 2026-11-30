/*
 * Copyright (C) 2022 SingleStore, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.dremio.exec.store.jdbc.conf;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.apache.calcite.rel.type.RelDataType;
import org.apache.calcite.rel.type.RelDataTypeFactory;
import org.apache.calcite.sql.SqlCall;
import org.apache.calcite.sql.SqlLiteral;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.parser.SqlParserPos;
import org.apache.calcite.sql.pretty.SqlPrettyWriter;
import org.apache.calcite.sql.type.SqlTypeName;
import org.apache.calcite.sql.fun.SqlStdOperatorTable;
import org.apache.calcite.jdbc.JavaTypeFactoryImpl;
import org.junit.Test;

import com.dremio.exec.store.jdbc.dialect.arp.ArpDialect;

/**
 * Pushdown of a varchar comparison replaces the projected column with the
 * literal wrapped in a cast. SingleStore rejects CAST(... AS VARCHAR).
 */
public class SingleStoreCastSpecTest {

  @Test
  public void varcharLiteralCastUsesChar() {
    ArpDialect dialect = SingleStoreConf.getDialectSingleton();
    RelDataTypeFactory typeFactory = new JavaTypeFactoryImpl();
    RelDataType varchar = typeFactory.createSqlType(SqlTypeName.VARCHAR);
    SqlNode castSpec = dialect.getCastSpec(varchar);

    SqlLiteral literal = SqlLiteral.createCharString("MobilePrepaid", SqlParserPos.ZERO);
    SqlCall cast = SqlStdOperatorTable.CAST.createCall(SqlParserPos.ZERO, literal, castSpec);

    SqlPrettyWriter writer = new SqlPrettyWriter(dialect);
    writer.setAlwaysUseParentheses(false);
    writer.setSelectListItemsOnSeparateLines(false);
    writer.setIndentation(0);
    cast.unparse(writer, 0, 0);

    String sql = writer.toString().replaceAll("\\s+", " ").trim();
    assertFalse(sql.toUpperCase().contains("VARCHAR"));
    assertEquals("CAST('MobilePrepaid' AS CHAR)", sql);
  }
}
