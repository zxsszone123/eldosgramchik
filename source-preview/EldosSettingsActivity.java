/*
 * eldosgram — a mod of Telegram for Android.
 * Licensed under GNU GPL v2 or later, same as the rest of this project.
 *
 * Settings screen for every toggle EldosConfig exposes. Reachable from
 * Settings -> Eldosgram.
 */
package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.EldosConfig;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.ShadowSectionCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

public class EldosSettingsActivity extends BaseFragment {

    private RecyclerListView listView;
    private ListAdapter adapter;

    private int rowCount;

    private int privacyHeaderRow;
    private int hideTypingRow;
    private int ghostModeRow;
    private int privacyShadowRow;

    private int comfortHeaderRow;
    private int ignoreNoForwardsRow;
    private int comfortShadowRow;

    private int interfaceHeaderRow;
    private int hideSponsoredRow;
    private int interfaceShadowRow;

    private int messagesHeaderRow;
    private int keepDeletedRow;
    private int messagesInfoRow;

    private void updateRows() {
        rowCount = 0;
        privacyHeaderRow = rowCount++;
        hideTypingRow = rowCount++;
        ghostModeRow = rowCount++;
        privacyShadowRow = rowCount++;

        comfortHeaderRow = rowCount++;
        ignoreNoForwardsRow = rowCount++;
        comfortShadowRow = rowCount++;

        interfaceHeaderRow = rowCount++;
        hideSponsoredRow = rowCount++;
        interfaceShadowRow = rowCount++;

        messagesHeaderRow = rowCount++;
        keepDeletedRow = rowCount++;
        messagesInfoRow = rowCount++;
    }

    @Override
    public boolean onFragmentCreate() {
        updateRows();
        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle("Eldosgram");
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
        if (parentLayout != null && parentLayout.isRightLayout()) {
            simpleActionBar.setBackButtonImage(R.drawable.ic_ab_close);
        }

        fragmentView = new FrameLayout(context);
        FrameLayout frameLayout = (FrameLayout) fragmentView;
        frameLayout.setBackgroundColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_windowBackgroundGray));

        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        listView.setVerticalScrollBarEnabled(false);
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        listView.setAdapter(adapter = new ListAdapter(context));
        listView.setOnItemClickListener((view, position, x, y) -> {
            if (view instanceof TextCheckCell) {
                boolean newValue;
                if (position == hideTypingRow) {
                    newValue = !EldosConfig.hideTyping();
                    EldosConfig.setHideTyping(newValue);
                } else if (position == ghostModeRow) {
                    newValue = !EldosConfig.ghostMode();
                    EldosConfig.setGhostMode(newValue);
                } else if (position == ignoreNoForwardsRow) {
                    newValue = !EldosConfig.ignoreNoForwards();
                    EldosConfig.setIgnoreNoForwards(newValue);
                } else if (position == hideSponsoredRow) {
                    newValue = !EldosConfig.hideSponsoredMessages();
                    EldosConfig.setHideSponsoredMessages(newValue);
                } else if (position == keepDeletedRow) {
                    newValue = !EldosConfig.keepDeletedMessages();
                    EldosConfig.setKeepDeletedMessages(newValue);
                } else {
                    return;
                }
                ((TextCheckCell) view).setChecked(newValue);
            }
        });

        return fragmentView;
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private final Context mContext;

        ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int position = holder.getAdapterPosition();
            return position == hideTypingRow || position == ghostModeRow || position == ignoreNoForwardsRow
                    || position == hideSponsoredRow || position == keepDeletedRow;
        }

        @Override
        public int getItemCount() {
            return rowCount;
        }

        @Override
        public int getItemViewType(int position) {
            if (position == privacyHeaderRow || position == comfortHeaderRow || position == interfaceHeaderRow || position == messagesHeaderRow) {
                return 0;
            } else if (position == privacyShadowRow || position == comfortShadowRow || position == interfaceShadowRow) {
                return 2;
            } else if (position == messagesInfoRow) {
                return 3;
            }
            return 1;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case 0:
                    view = new HeaderCell(mContext);
                    break;
                case 2:
                    view = new ShadowSectionCell(mContext);
                    break;
                case 3:
                    view = new TextInfoPrivacyCell(mContext);
                    break;
                case 1:
                default:
                    view = new TextCheckCell(mContext);
                    break;
            }
            view.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (position == privacyHeaderRow) {
                ((HeaderCell) holder.itemView).setText("Приватность");
            } else if (position == comfortHeaderRow) {
                ((HeaderCell) holder.itemView).setText("Удобство");
            } else if (position == interfaceHeaderRow) {
                ((HeaderCell) holder.itemView).setText("Интерфейс");
            } else if (position == messagesHeaderRow) {
                ((HeaderCell) holder.itemView).setText("Сообщения");
            } else if (position == hideTypingRow) {
                ((TextCheckCell) holder.itemView).setTextAndCheck("Скрывать \"печатает...\"", EldosConfig.hideTyping(), true);
            } else if (position == ghostModeRow) {
                ((TextCheckCell) holder.itemView).setTextAndValueAndCheck("Режим призрака", "Не отправлять подтверждение прочтения в личных чатах", EldosConfig.ghostMode(), true, false);
            } else if (position == ignoreNoForwardsRow) {
                ((TextCheckCell) holder.itemView).setTextAndValueAndCheck("Снять запрет пересылки", "Разрешает пересылать и копировать из защищённых чатов и каналов", EldosConfig.ignoreNoForwards(), true, false);
            } else if (position == hideSponsoredRow) {
                ((TextCheckCell) holder.itemView).setTextAndCheck("Скрывать рекламные сообщения", EldosConfig.hideSponsoredMessages(), false);
            } else if (position == keepDeletedRow) {
                ((TextCheckCell) holder.itemView).setTextAndCheck("Показывать удалённые сообщения", EldosConfig.keepDeletedMessages(), false);
            } else if (position == messagesInfoRow) {
                ((TextInfoPrivacyCell) holder.itemView).setText("Если включено, сообщения, удалённые собеседником, остаются видны в чате с пометкой \"Удалено\".");
            }
        }
    }
}
