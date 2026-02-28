//package com.hoolai.access.open.fastaccess.announcement;
//
//import android.annotation.SuppressLint;
//import android.graphics.Color;
//import android.view.LayoutInflater;
//import android.view.MotionEvent;
//import android.view.View;
//import android.view.ViewGroup;
//import android.view.ViewParent;
//import android.webkit.WebResourceRequest;
//import android.webkit.WebSettings;
//import android.webkit.WebView;
//import android.webkit.WebViewClient;
//import android.widget.LinearLayout;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.hoolai.access.open.fastaccess.channel.result.AnnouncementResult;
//import com.hoolai.access.open.fastaccess.utils.Logger;
//import com.hoolai.access.open.fastaccess.utils.ResUtils;
//import com.hoolai.access.open.fastaccess.utils.ScreenUtils;
//import com.hoolai.access.open.fastaccess.view.HLButton;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.concurrent.atomic.AtomicInteger;
//
///**
// * @author: zyb
// * @desc: 竖屏公告列表适配器
// * @date:
// */
//public class PortraitExpandableAdapter extends RecyclerView.Adapter<PortraitExpandableAdapter.ViewHolder> {
//    private List<AnnouncementResult> list = new ArrayList<>();
//    private AtomicInteger selectedPosition = new AtomicInteger(0);
//    private final AnnouncementTheme theme;
//    private RecyclerView recyclerView;
//
//    public PortraitExpandableAdapter(AnnouncementTheme theme) {
//        this.theme = theme;
//    }
//
//    @Override
//    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
//        super.onAttachedToRecyclerView(recyclerView);
//        this.recyclerView = recyclerView;
//    }
//
//    @NonNull
//    @Override
//    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(parent.getContext()).inflate(ResUtils.getLayoutId("item_portrait_announcement"), parent, false);
//        return new ViewHolder(view);
//    }
//
//    @SuppressLint("ClickableViewAccessibility")
//    @Override
//    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//        ViewGroup.LayoutParams tvParams = holder.titleView.getLayoutParams();
//        ViewGroup.LayoutParams wvParams = holder.webView.getLayoutParams();
//        ViewGroup.MarginLayoutParams wvMarginParams = (ViewGroup.MarginLayoutParams) holder.webView.getLayoutParams();
//        ViewGroup.MarginLayoutParams layoutMarginParams = (ViewGroup.MarginLayoutParams) holder.webViewParentLayout.getLayoutParams();
//        //重新计算webview的高度，列表高度 - 两个按钮高度 - webview的上下margin值 - webview父布局两个向下的margin值
//        wvParams.height = recyclerView.getHeight() - tvParams.height * 2 - wvMarginParams.topMargin
//                - wvMarginParams.bottomMargin - layoutMarginParams.bottomMargin * 2;
//        holder.webView.setLayoutParams(wvParams);
//        AnnouncementResult item = list.get(position);
//        holder.titleView.setText(item.getTitle());
//        // 硬件加速下的透明支持
//        holder.webView.setLayerType(WebView.LAYER_TYPE_HARDWARE, null);
//        holder.webView.loadDataWithBaseURL(null, item.getContent(), "text/html", "UTF-8", null);
//        holder.webView.setOnTouchListener((v, event) -> {
//            switch (event.getAction()) {
//                case MotionEvent.ACTION_DOWN:
//                case MotionEvent.ACTION_MOVE:
//                    v.getParent().requestDisallowInterceptTouchEvent(true);
//                    break;
//                case MotionEvent.ACTION_UP:
//                case MotionEvent.ACTION_CANCEL:
//                    v.getParent().requestDisallowInterceptTouchEvent(false);
//                    break;
//                default:
//            }
//            return false;
//        });
//        holder.titleView.setTextColor(theme.getItemColor());
//        if (item.isExpanded()) {
//            holder.titleView.setBackgroundColor(theme.getItemSelectBgColor());
//            holder.webView.setVisibility(View.VISIBLE);
//            holder.titleView.invalidate();
//        } else {
//            holder.titleView.setBackgroundColor(theme.getItemBgColor());
//            holder.webView.setVisibility(View.GONE);
//        }
//        holder.titleView.setOnClickListener(v -> {
//            expandItem(position);
//            int relative = getBottomRelativeByView(holder.titleView);
//            int webViewHeight = ScreenUtils.dp2px(v.getContext(), 300);
////            int targetPosition = relative < webViewHeight ? Math.min(position + 1, list.size() - 1) : position + 1;
//            int targetPosition = Math.min(position + 1, list.size() - 1);
//            Logger.i("relative = " + relative + ", webViewHeight: " + webViewHeight + "， 位置：" + targetPosition);
//            recyclerView.smoothScrollToPosition(targetPosition);
//            notifyItemChanged(position);
//        });
//    }
//
//    private void expandItem(int newPosition) {
//        if (newPosition == selectedPosition.get()) {
//            AnnouncementResult item = list.get(newPosition);
//            item.setExpanded(!item.isExpanded());
//            notifyItemChanged(newPosition);
//        } else {
//            AnnouncementResult item0 = list.get(selectedPosition.get());
//            if (item0.isExpanded()) {
//                item0.setExpanded(false);
//                notifyItemChanged(selectedPosition.get());
//            }
//            selectedPosition.set(newPosition);
//            AnnouncementResult item = list.get(newPosition);
//            item.setExpanded(true);
//        }
//    }
//
//    private int getBottomRelativeByView(View view) {
//        int totalHeight = 0;
//        ViewParent parent = recyclerView.getParent();
//        if (parent instanceof ViewGroup) {
//            ViewGroup parentView = (ViewGroup) parent;
//            int[] parentLocation = new int[2];
//            parentView.getLocationOnScreen(parentLocation);
//            totalHeight = parentLocation[1] + parentView.getHeight();
//        }
//        int[] itemLocation = new int[2];
//        view.getLocationOnScreen(itemLocation);
//        int itemBottomOnScreen = itemLocation[1] + view.getHeight();
//        return totalHeight - itemBottomOnScreen;
//    }
//
//    @Override
//    public int getItemCount() {
//        return list.size();
//    }
//
//    public static class ViewHolder extends RecyclerView.ViewHolder {
//        WebView webView;
//        HLButton titleView;
//        LinearLayout webViewParentLayout;
//
//        public ViewHolder(@NonNull View itemView) {
//            super(itemView);
//            webView = itemView.findViewById(ResUtils.getViewId("item_announcement0_webview"));
//            titleView = itemView.findViewById(ResUtils.getViewId("item_announcement0_tv"));
//            webViewParentLayout = itemView.findViewById(ResUtils.getViewId("item_announcement0_webview_layout"));
//
//
//            WebSettings settings = webView.getSettings();
//            settings.setJavaScriptEnabled(false);
//            settings.setLoadWithOverviewMode(true);
//            settings.setUseWideViewPort(true);
//            settings.setTextZoom(100);
//            settings.setMinimumFontSize(14);
//            settings.setMinimumLogicalFontSize(14);
//
////            // 禁用横向滚动
//            settings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.NORMAL);
////            settings.setUseWideViewPort(true);      // 关键：启用viewport支持
////            settings.setLoadWithOverviewMode(true);// 关键：按屏幕宽度缩放
//
//            // 设置WebView不占用额外空间
//            webView.setVerticalScrollBarEnabled(false);
//            webView.setHorizontalScrollBarEnabled(false);
//            webView.setWebViewClient(new WebViewClient() {
//                @Override
//                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
//                    return true;
//                }
//
//                @Override
//                public boolean shouldOverrideUrlLoading(WebView view, String url) {
//                    return true;
//                }
//
//                @Override
//                public void onPageFinished(WebView view, String url) {
//                    super.onPageFinished(view, url);
//                }
//            });
//            webView.setBackgroundColor(Color.TRANSPARENT);
//            webView.setBackgroundResource(android.R.color.transparent);
//        }
//    }
//
//    public void setData(List<AnnouncementResult> data) {
//        list = data;
//        if (!list.isEmpty()) {
//            list.get(0).setExpanded(true);
//        }
//    }
//}
