/*
 * DBeaver - Universal Database Manager
 * Copyright (C) 2010-2026 DBeaver Corp and others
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
package org.jkiss.dbeaver.model.data;

import java.util.Objects;

// dbeaver-mm K162: a raw SQL expression cell value (e.g. now()); written into SQL unquoted, never bound. Not a DBDValue so it never counts as null.
public final class DBDRawSQLValue {

    private final String sql;

    private DBDRawSQLValue(String sql) {
        this.sql = sql;
    }

    public static DBDRawSQLValue of(String sql) {
        if (sql == null || sql.isEmpty()) {
            throw new IllegalArgumentException("SQL text must not be empty");
        }
        return new DBDRawSQLValue(sql);
    }

    public String getSql() {
        return sql;
    }

    @Override
    public String toString() {
        return sql;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof DBDRawSQLValue)) {
            return false;
        }
        return Objects.equals(sql, ((DBDRawSQLValue) obj).sql);
    }

    @Override
    public int hashCode() {
        return sql.hashCode();
    }

    public static boolean isRaw(Object v) {
        return v instanceof DBDRawSQLValue;
    }
}
