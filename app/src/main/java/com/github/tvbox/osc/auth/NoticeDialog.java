package com.github.tvbox.osc.auth;

import android.app.Activity;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;


import com.bumptech.glide.Glide;

/**
 * 公告弹窗（图文）。同一个版本号的公告每台设备只弹一次，后台重新保存公告后版本号递增，会再弹一次。
 */
public final class NoticeDialog {

    private static final String KEY_SEEN = "fusiontv_popup_seen";

    private static android.app.Dialog showing;

    private NoticeDialog() {
    }

    /** 不检查"是否看过"，直接弹（由调用方按显示方式决定）。 */
    public static void showNow(Activity activity, FusionApi.Popup popup) {
        if (popup == null || activity == null || activity.isFinishing()) return;
        if (showing != null && showing.isShowing()) return;
        if (popup.title.isEmpty() && popup.body.isEmpty() && popup.imageUrl.isEmpty()) return;
        show(activity, popup);
    }

    public static void maybeShow(Activity activity, FusionApi.Popup popup) {
        if (popup == null || activity == null || activity.isFinishing()) return;
        if (showing != null && showing.isShowing()) return;
        if (popup.title.isEmpty() && popup.body.isEmpty() && popup.imageUrl.isEmpty()) return;
        if (popup.version == Prefers.getInt(KEY_SEEN, 0)) return;
        Prefers.put(KEY_SEEN, popup.version);
        show(activity, popup);
    }

    private static int dp(Activity a, float v) {
        return FusionUi.px(a, v);
    }

    private static void show(Activity activity, FusionApi.Popup popup) {
        int dialogWidth = FusionUi.dialogWidth(activity);
        int ink = 0xFF222222;

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 8), dp(activity, 2));
        if (!popup.imageUrl.isEmpty()) {
            final ImageView image = new ImageView(activity);
            image.setAdjustViewBounds(true);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int maxH = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.42f);
            image.setMaxHeight(maxH);
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ip.bottomMargin = dp(activity, 12);
            content.addView(image, ip);
            Glide.with(activity.getApplicationContext()).load(popup.imageUrl)
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(com.bumptech.glide.load.engine.GlideException e, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, boolean isFirstResource) {
                            image.setVisibility(android.view.View.GONE);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model, com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            return false;
                        }
                    })
                    .into(image);
        }
        if (!popup.body.isEmpty()) {
            TextView body = new TextView(activity);
            body.setText(popup.body);
            body.setTextColor(ink);
            FusionUi.size(activity, body, 16);
            body.setLineSpacing(0, 1.25f);
            body.setGravity(Gravity.START);
            content.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(content);

        final FusionDialog d = new FusionDialog(activity).title(popup.title).content(scroll);
        if (!popup.btnText.isEmpty() && !popup.btnUrl.isEmpty()) {
            d.button(popup.btnText, false, v -> openUrl(activity, popup.btnUrl));
        }
        d.button("确定", true, v -> d.dismiss());
        showing = d.getDialog();
        d.setOnDismissListener(x -> showing = null);
        d.show();
    }

    private static void openUrl(Activity activity, String url) {
        try {
            android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url));
            i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(i);
        } catch (Exception e) {
            android.widget.Toast.makeText(activity, "无法打开链接", android.widget.Toast.LENGTH_LONG).show();
        }
    }
}
