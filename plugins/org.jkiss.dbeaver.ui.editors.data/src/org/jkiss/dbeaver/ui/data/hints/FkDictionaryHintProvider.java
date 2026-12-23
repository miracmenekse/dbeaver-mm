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
package org.jkiss.dbeaver.ui.data.hints;

import org.jkiss.code.NotNull;
import org.jkiss.code.Nullable;
import org.jkiss.dbeaver.model.data.DBDAttributeBinding;
import org.jkiss.dbeaver.model.data.DBDResultSetModel;
import org.jkiss.dbeaver.model.data.DBDValueRow;
import org.jkiss.dbeaver.model.data.hints.DBDCellHintProvider;
import org.jkiss.dbeaver.model.data.hints.DBDValueHint;
import org.jkiss.dbeaver.model.data.hints.DBDValueHintContext;
import org.jkiss.dbeaver.model.data.hints.ValueHintText;
import org.jkiss.dbeaver.model.runtime.DBRProgressMonitor;
import org.jkiss.dbeaver.ui.controls.resultset.ResultSetRow;
import org.jkiss.utils.CommonUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

/**
 * dbeaver-mm FK dictionary PoC, A2: shows the dictionary description next to a foreign key value
 * as a cell hint ({@code 2  Aktif}) instead of appending it to the cell text ({@code 2 | Aktif}).
 * <p>
 * The grid draws hints in the dimmed hint color, so the id keeps full contrast; copy, filter and
 * sort see the real value only; and the hint can be switched off in the result set hint settings.
 * <p>
 * Registered with {@code association="false"}: association providers are skipped when the
 * binding's referrers are not loaded yet, which is exactly the lazy-metadata case the PoC had to
 * work around. {@link FkDictionaryLabels} does its own FK detection instead.
 */
public class FkDictionaryHintProvider implements DBDCellHintProvider {

    /** Chars reserved for the label when a column is packed; the grid caps this at 16 anyway. */
    private static final int LABEL_HINT_SIZE = 16;

    @Nullable
    @Override
    public DBDValueHint[] getCellHints(
        @NotNull DBDResultSetModel model,
        @NotNull DBDAttributeBinding attribute,
        @NotNull DBDValueRow row,
        @Nullable Object value,
        @NotNull EnumSet<DBDValueHint.HintType> types,
        int options
    ) {
        // dbeaver-mm K69: data_tp/row_id pair - the target table name of the type id replaces the FK label,
        // the in-cell picker (K5) stays
        String typeTable = types.contains(DBDValueHint.HintType.STRING) && DataTpStore.isDataTp(attribute.getName())
            ? DataTpLabels.getTypeTable(attribute, value) : null;
        DBDValueHint pairHint = CommonUtils.isEmpty(typeTable) ? null : new ValueHintText(typeTable, typeTable, null);
        // dbeaver-mm K70: row_id - description of the target row, read with the same row's data_tp value
        if (pairHint == null && types.contains(DBDValueHint.HintType.STRING) && DataTpStore.isRowId(attribute.getName())) {
            Object dataTpValue = getDataTpValue(model, row);
            String rowLabel = DataTpLabels.getRowLabel(attribute, dataTpValue, value);
            if (!CommonUtils.isEmpty(rowLabel)) {
                pairHint = DataTpLabels.isExternal(attribute, dataTpValue)
                    ? new ExternalHint(rowLabel) : new ValueHintText(rowLabel, rowLabel, null);
            }
        }
        if (FkDictionaryLabels.getAssociation(attribute) == null) {
            return pairHint == null ? null : new DBDValueHint[]{pairHint};
        }
        List<DBDValueHint> hints = new ArrayList<>(2);
        if (pairHint != null) {
            hints.add(pairHint);
        } else if (types.contains(DBDValueHint.HintType.STRING)) {
            String label = FkDictionaryLabels.getLabel(attribute, value);
            if (!CommonUtils.isEmpty(label)) {
                hints.add(FkDictionaryLabels.isExternal(attribute) ? new ExternalHint(label) : new ValueHintText(label, label, null));
            }
        }
        if (types.contains(DBDValueHint.HintType.ACTION) && row instanceof ResultSetRow rsRow) {
            // dbeaver-mm K5: in-cell "pick value" button (shown on hover / focus like the link icon)
            hints.add(new ValueHintFkPicker(attribute, rsRow, value));
        }
        return hints.isEmpty() ? null : hints.toArray(new DBDValueHint[0]);
    }

    /** dbeaver-mm K70: the {@code data_tp} value of {@code row}, found by column name; null if none. */
    @Nullable
    private static Object getDataTpValue(@NotNull DBDResultSetModel model, @NotNull DBDValueRow row) {
        try {
            for (DBDAttributeBinding binding : model.getAttributes()) {
                if (DataTpStore.isDataTp(binding.getName())) {
                    return model.getCellValue(binding, row);
                }
            }
        } catch (Exception e) {
            // no data_tp value, no label
        }
        return null;
    }

    /**
     * dbeaver-mm K1: label resolved through a virtual FK into another connection; the grid paints it
     * in its own color so it is not mistaken for data of this database.
     */
    public static class ExternalHint extends ValueHintText {
        ExternalHint(@NotNull String label) {
            super(label, label, null);
        }
    }

    @Override
    public int getAttributeHintSize(@NotNull DBDValueHintContext context, @NotNull DBDAttributeBinding attribute) {
        // dbeaver-mm K69: the data_tp cell also carries a label; dbeaver-mm K70: so does row_id
        if (DataTpStore.isDataTp(attribute.getName()) || DataTpStore.isRowId(attribute.getName())) {
            return LABEL_HINT_SIZE;
        }
        return FkDictionaryLabels.getAssociation(attribute) != null ? LABEL_HINT_SIZE : 0;
    }

    @Override
    public void cacheRequiredData(
        @NotNull DBRProgressMonitor monitor,
        @NotNull DBDValueHintContext context,
        @NotNull Collection<DBDAttributeBinding> attributes,
        @NotNull Collection<? extends DBDValueRow> rows,
        boolean cleanupCache
    ) {
        if (cleanupCache) {
            // dbeaver-mm K167: yalnız bu sonucun sütunları unutulur; diğer sekmelerin etiketleri kalır
            FkDictionaryLabels.forget(attributes);
        }
        // dbeaver-mm K69: the pair's target table names, once per connection
        DBDAttributeBinding dataTp = null;
        DBDAttributeBinding rowId = null;
        for (DBDAttributeBinding attr : attributes) {
            // dbeaver-mm K93: yalnız ilk tip sütunu data_tp olarak seçilir; ikinci tip sütunu row_id dalına düşmez
            if (dataTp == null && DataTpStore.isDataTp(attr.getName())) {
                dataTp = attr;
            } else if (DataTpStore.isRowId(attr.getName())) {
                rowId = attr;
            }
        }
        if (dataTp != null && rowId != null) {
            DataTpLabels.prefetchTypes(monitor, dataTp);
            // dbeaver-mm K94: a refresh makes only this result's labels read again, other grids keep theirs
            if (cleanupCache) {
                DataTpLabels.forgetRows(dataTp, rowId, rows);
            }
            // dbeaver-mm K70: then the target rows' descriptions, grouped by target table
            DataTpLabels.prefetchRows(monitor, dataTp, rowId, rows);
        }
        for (DBDAttributeBinding attr : attributes) {
            // Nested attributes (documents, arrays) are not table foreign keys
            if (attr.getParentObject() != null || FkDictionaryLabels.getAssociation(attr) == null) {
                continue;
            }
            int index = attr.getOrdinalPosition();
            List<Object> values = new ArrayList<>(rows.size());
            for (DBDValueRow row : rows) {
                Object[] rowValues = row.getValues();
                if (index >= 0 && index < rowValues.length) {
                    values.add(rowValues[index]);
                }
            }
            FkDictionaryLabels.prefetch(monitor, attr, values);
        }
    }
}
