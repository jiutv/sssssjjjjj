package com.github.tvbox.osc.ui.adapter;

import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ConvertUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.bean.VodInfo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * 选集 Adapter（三态）
 * 当前集：accent soft 底 + accent 描边（selector 的 state_selected）
 * 已看：集名前加 ✓、文字降为 secondary，背景保持玻璃
 * 未看：玻璃底 + 主文字色
 */
public class SeriesAdapter extends BaseQuickAdapter<VodInfo.VodSeries, BaseViewHolder> {
    private boolean isGird;
    private Set<String> seenNames = new HashSet<>();

    public SeriesAdapter(boolean isGird) {
        super(R.layout.item_series, new ArrayList<>());
        this.isGird = isGird;
    }

    /** 已看集名集合（后台查询后回填） */
    public void setSeenNames(Set<String> names) {
        seenNames = names == null ? new HashSet<>() : names;
        notifyDataSetChanged();
    }

    @Override
    protected void convert(BaseViewHolder helper, VodInfo.VodSeries item) {
        View sl = helper.getView(R.id.sl);
        TextView tvSeries = helper.getView(R.id.tvSeries);
        sl.setSelected(item.selected);

        boolean seen = !item.selected && item.name != null && seenNames.contains(item.name);
        if (seen) {
            tvSeries.setText("✓ " + item.name);
            tvSeries.setTextColor(themeColor(R.attr.skin_text_secondary));
        } else {
            tvSeries.setText(item.name);
            // 恢复 selector 色，避免复用 item 时残留已看的灰色
            tvSeries.setTextColor(ContextCompat.getColorStateList(mContext, R.color.selector_series_chip_text));
        }

        if (!isGird) {
            ViewGroup.LayoutParams layoutParams = sl.getLayoutParams();
            layoutParams.width = ConvertUtils.dp2px(120);
            sl.setLayoutParams(layoutParams);
        }
    }

    private int themeColor(int attr) {
        TypedValue tv = new TypedValue();
        if (mContext.getTheme().resolveAttribute(attr, tv, true)) {
            if (tv.resourceId != 0) {
                return ContextCompat.getColor(mContext, tv.resourceId);
            }
            return tv.data;
        }
        return 0xFF999999;
    }

    public void setGird(boolean gird) {
        isGird = gird;
    }
}
