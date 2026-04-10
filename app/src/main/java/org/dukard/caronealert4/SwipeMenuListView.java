package org.dukard.caronealert4;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Interpolator;
import android.widget.ListAdapter;
import android.widget.ListView;

/**
 * @author baoyz
 * @date 2014-8-18
 */
public class SwipeMenuListView extends ListView {

    private static final int TOUCH_STATE_NONE = 0;
    private static final int TOUCH_STATE_X = 1;
    private static final int TOUCH_STATE_Y = 2;

    public static final int DIRECTION_LEFT = 1;
    public static final int DIRECTION_RIGHT = -1;
    private int mDirection = 1;//swipe from right to left by default

    private int MAX_Y = 5;
    private int MAX_X = 3;
    private float mDownX;
    private float mDownY;
    private int mTouchState;
    private int mTouchPosition;
    private SwipeMenuLayout mTouchView;
    private OnSwipeListener mOnSwipeListener;

    private SwipeMenuCreator mMenuCreator;
    private OnMenuItemClickListener mOnMenuItemClickListener;
    private OnMenuStateChangeListener mOnMenuStateChangeListener;
    private Interpolator mCloseInterpolator;
    private Interpolator mOpenInterpolator;

    public SwipeMenuListView(Context context) {
        super(context);
        init();
    }

    public SwipeMenuListView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    public SwipeMenuListView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        MAX_X = dp2px(MAX_X);
        MAX_Y = dp2px(MAX_Y);
        mTouchState = TOUCH_STATE_NONE;
    }

    @Override
    public void setAdapter(ListAdapter adapter) {
        super.setAdapter(new SwipeMenuAdapter(getContext(), adapter) {
            @Override
            public void createMenu(SwipeMenu menu) {
                if (mMenuCreator != null) {
                    mMenuCreator.create(menu);
                }
            }

            @Override
            public void onItemClick(SwipeMenuView view, SwipeMenu menu,
                                    int index) {
                boolean flag = false;
                if (mOnMenuItemClickListener != null) {
                    flag = mOnMenuItemClickListener.onMenuItemClick(
                            view.getPosition(), menu, index);
                }
                if (mTouchView != null && !flag) {
                    mTouchView.smoothCloseMenu();
                }
            }
        });
    }

    public void setCloseInterpolator(Interpolator interpolator) {
        mCloseInterpolator = interpolator;
    }

    public void setOpenInterpolator(Interpolator interpolator) {
        mOpenInterpolator = interpolator;
    }

    public Interpolator getOpenInterpolator() {
        return mOpenInterpolator;
    }

    public Interpolator getCloseInterpolator() {
        return mCloseInterpolator;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        //√•≈ì¬®√¶‚Äπ¬¶√¶ÀÜ¬™√•¬§‚Äû√•¬§‚Äû√ßÔøΩ‚Ä†√Ø¬º≈í√•≈ì¬®√¶¬ª‚Äò√•≈†¬®√®¬Æ¬æ√ß¬Ω¬Æ√§¬∫‚Ä†√ß‚Äö¬π√•‚Ä°¬ª√§¬∫‚Äπ√§¬ª¬∂√ß≈°‚Äû√•≈ì¬∞√¶‚Äì¬π√§¬π≈∏√®∆í¬Ωswip√Ø¬º≈í√ß‚Äö¬π√•‚Ä°¬ª√¶‚Äî¬∂√•ÔøΩÀÜ√§¬∏ÔøΩ√®∆í¬Ω√•¬Ω¬±√•‚ÄúÔøΩ√•≈Ω≈∏√¶ÔøΩ¬•√ß≈°‚Äû√ß‚Äö¬π√•‚Ä°¬ª√§¬∫‚Äπ√§¬ª¬∂
        int action = ev.getAction();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                mDownX = ev.getX();
                mDownY = ev.getY();
                boolean handled = super.onInterceptTouchEvent(ev);
                mTouchState = TOUCH_STATE_NONE;
                mTouchPosition = pointToPosition((int) ev.getX(), (int) ev.getY());
                View view = getChildAt(mTouchPosition - getFirstVisiblePosition());

                //√•ÔøΩ¬™√•≈ì¬®√ß¬©¬∫√ß≈°‚Äû√¶‚Äî¬∂√•‚Ç¨‚Ñ¢√®¬µ‚Äπ√•‚Ç¨¬º √§¬ª¬•√•‚Ä¶ÔøΩ√¶¬ØÔøΩ√¶¬¨¬°√®¬ß¬¶√¶‚Äò¬∏√©∆í¬Ω√®¬µ‚Äπ√•‚Ç¨¬º√Ø¬º≈í√§¬º≈°√¶≈ì‚Ä∞√•¬§≈°√§¬∏¬™open√ß≈†¬∂√¶‚Ç¨ÔøΩ
                if (view instanceof SwipeMenuLayout) {
                    //√•¬¶‚Äö√¶≈æ≈ì√¶≈ì‚Ä∞√¶‚Ä∞‚Äú√•¬º‚Ç¨√§¬∫‚Ä† √•¬∞¬±√¶‚Äπ¬¶√¶ÀÜ¬™.
                    if (mTouchView != null && mTouchView.isOpen() && !inRangeOfView(mTouchView.getMenuView(), ev)) {
                        return true;
                    }
                    mTouchView = (SwipeMenuLayout) view;
                    mTouchView.setSwipeDirection(mDirection);
                }
                //√•¬¶‚Äö√¶≈æ≈ì√¶‚Äò¬∏√•≈ì¬®√•ÔøΩ¬¶√•¬§‚Äì√§¬∏¬™view
                if (mTouchView != null && mTouchView.isOpen() && view != mTouchView) {
                    handled = true;
                }

                if (mTouchView != null) {
                    mTouchView.onSwipe(ev);
                }
                return handled;
            case MotionEvent.ACTION_MOVE:
                float dy = Math.abs((ev.getY() - mDownY));
                float dx = Math.abs((ev.getX() - mDownX));
                if (Math.abs(dy) > MAX_Y || Math.abs(dx) > MAX_X) {
                    //√¶¬ØÔøΩ√¶¬¨¬°√¶‚Äπ¬¶√¶ÀÜ¬™√ß≈°‚Äûdown√©∆í¬Ω√¶≈†≈†√®¬ß¬¶√¶‚Äò¬∏√ß≈†¬∂√¶‚Ç¨ÔøΩ√®¬Æ¬æ√ß¬Ω¬Æ√¶ÀÜÔøΩ√§¬∫‚Ä†TOUCH_STATE_NONE √•ÔøΩ¬™√¶≈ì‚Ä∞√®¬ø‚Ä?√•‚Ä∫≈ætrue√¶‚Ä∞ÔøΩ√§¬º≈°√®¬µ¬∞onTouchEvent √¶‚Ä∞‚Ç¨√§¬ª¬•√•‚Ä†‚Ñ¢√•≈ì¬®√®¬ø‚Ñ¢√©‚Ä°≈í√•¬∞¬±√•¬§≈∏√§¬∫‚Ä†
                    if (mTouchState == TOUCH_STATE_NONE) {
                        if (Math.abs(dy) > MAX_Y) {
                            mTouchState = TOUCH_STATE_Y;
                        } else if (dx > MAX_X) {
                            mTouchState = TOUCH_STATE_X;
                            if (mOnSwipeListener != null) {
                                mOnSwipeListener.onSwipeStart(mTouchPosition);
                            }
                        }
                    }
                    return true;
                }
        }
        return super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (ev.getAction() != MotionEvent.ACTION_DOWN && mTouchView == null)
            return super.onTouchEvent(ev);
        int action = ev.getAction();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                int oldPos = mTouchPosition;
                mDownX = ev.getX();
                mDownY = ev.getY();
                mTouchState = TOUCH_STATE_NONE;

                mTouchPosition = pointToPosition((int) ev.getX(), (int) ev.getY());

                if (mTouchPosition == oldPos && mTouchView != null
                        && mTouchView.isOpen()) {
                    mTouchState = TOUCH_STATE_X;
                    mTouchView.onSwipe(ev);
                    return true;
                }

                View view = getChildAt(mTouchPosition - getFirstVisiblePosition());

                if (mTouchView != null && mTouchView.isOpen()) {
                    mTouchView.smoothCloseMenu();
                    mTouchView = null;
                    // return super.onTouchEvent(ev);
                    // try to cancel the touch event
                    MotionEvent cancelEvent = MotionEvent.obtain(ev);
                    cancelEvent.setAction(MotionEvent.ACTION_CANCEL);
                    onTouchEvent(cancelEvent);
                    if (mOnMenuStateChangeListener != null) {
                        mOnMenuStateChangeListener.onMenuClose(oldPos);
                    }
                    return true;
                }
                if (view instanceof SwipeMenuLayout) {
                    mTouchView = (SwipeMenuLayout) view;
                    mTouchView.setSwipeDirection(mDirection);
                }
                if (mTouchView != null) {
                    mTouchView.onSwipe(ev);
                }
                break;
            case MotionEvent.ACTION_MOVE:
                //√¶≈ì‚Ä∞√§¬∫‚Ä∫√•ÔøΩ¬Ø√®∆í¬Ω√¶≈ì‚Ä∞header,√®¬¶ÔøΩ√•‚Ä°ÔøΩ√•≈Ω¬ªheader√•‚Ä†ÔøΩ√•ÀÜ¬§√¶‚Äì¬≠
                mTouchPosition = pointToPosition((int) ev.getX(), (int) ev.getY()) - getHeaderViewsCount();
                //√•¬¶‚Äö√¶≈æ≈ì√¶¬ª‚Äò√•≈†¬®√§¬∫‚Ä†√§¬∏‚Ç¨√§¬∏‚Äπ√¶¬≤¬°√•¬Æ≈í√•‚Ä¶¬®√•¬±‚Ä¢√ß≈Ω¬∞√Ø¬º≈í√•¬∞¬±√¶‚Ä?¬∂√•‚Ä∫≈æ√•≈Ω¬ª√Ø¬º≈í√®¬ø‚Ñ¢√¶‚Äî¬∂√•‚Ç¨‚Ñ¢mTouchView√•¬∑¬≤√ß¬ªÔøΩ√®¬µ‚Äπ√•‚Ç¨¬º√Ø¬º≈í√•‚Ä†ÔøΩ√¶¬ª‚Äò√•≈†¬®√•ÔøΩ¬¶√•¬§‚Äì√§¬∏‚Ç¨√§¬∏¬™√§¬∏ÔøΩ√•ÔøΩ¬Ø√§¬ª¬•swip√ß≈°‚Äûview
                //√§¬º≈°√•¬Ø¬º√®‚Ä°¬¥mTouchView swip √£‚Ç¨‚Äö √¶‚Ä∞‚Ç¨√§¬ª¬•√®¬¶ÔøΩ√ß‚Ä?¬®√§¬ΩÔøΩ√ß¬Ω¬Æ√•ÀÜ¬§√¶‚Äì¬≠√¶Àú¬Ø√•ÔøΩ¬¶√¶¬ª‚Äò√•≈†¬®√ß≈°‚Äû√¶Àú¬Ø√§¬∏‚Ç¨√§¬∏¬™view
                if (!mTouchView.getSwipEnable() || mTouchPosition != mTouchView.getPosition()) {
                    break;
                }
                float dy = Math.abs((ev.getY() - mDownY));
                float dx = Math.abs((ev.getX() - mDownX));
                if (mTouchState == TOUCH_STATE_X) {
                    if (mTouchView != null) {
                        mTouchView.onSwipe(ev);
                    }
                    getSelector().setState(new int[]{0});
                    ev.setAction(MotionEvent.ACTION_CANCEL);
                    super.onTouchEvent(ev);
                    return true;
                } else if (mTouchState == TOUCH_STATE_NONE) {
                    if (Math.abs(dy) > MAX_Y) {
                        mTouchState = TOUCH_STATE_Y;
                    } else if (dx > MAX_X) {
                        mTouchState = TOUCH_STATE_X;
                        if (mOnSwipeListener != null) {
                            mOnSwipeListener.onSwipeStart(mTouchPosition);
                        }
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                if (mTouchState == TOUCH_STATE_X) {
                    if (mTouchView != null) {
                        boolean isBeforeOpen = mTouchView.isOpen();
                        mTouchView.onSwipe(ev);
                        boolean isAfterOpen = mTouchView.isOpen();
                        if (isBeforeOpen != isAfterOpen && mOnMenuStateChangeListener != null) {
                            if (isAfterOpen) {
                                mOnMenuStateChangeListener.onMenuOpen(mTouchPosition);
                            } else {
                                mOnMenuStateChangeListener.onMenuClose(mTouchPosition);
                            }
                        }
                        if (!isAfterOpen) {
                            mTouchPosition = -1;
                            mTouchView = null;
                        }
                    }
                    if (mOnSwipeListener != null) {
                        mOnSwipeListener.onSwipeEnd(mTouchPosition);
                    }
                    ev.setAction(MotionEvent.ACTION_CANCEL);
                    super.onTouchEvent(ev);
                    return true;
                }
                break;
        }
        return super.onTouchEvent(ev);
    }

    public void smoothOpenMenu(int position) {
        if (position >= getFirstVisiblePosition()
                && position <= getLastVisiblePosition()) {
            View view = getChildAt(position - getFirstVisiblePosition());
            if (view instanceof SwipeMenuLayout) {
                mTouchPosition = position;
                if (mTouchView != null && mTouchView.isOpen()) {
                    mTouchView.smoothCloseMenu();
                }
                mTouchView = (SwipeMenuLayout) view;
                mTouchView.setSwipeDirection(mDirection);
                mTouchView.smoothOpenMenu();
            }
        }
    }

    public void smoothCloseMenu(){
        if (mTouchView != null && mTouchView.isOpen()) {
            mTouchView.smoothCloseMenu();
        }
    }

    private int dp2px(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                getContext().getResources().getDisplayMetrics());
    }

    public void setMenuCreator(SwipeMenuCreator menuCreator) {
        this.mMenuCreator = menuCreator;
    }

    public void setOnMenuItemClickListener(
            OnMenuItemClickListener onMenuItemClickListener) {
        this.mOnMenuItemClickListener = onMenuItemClickListener;
    }

    public void setOnSwipeListener(OnSwipeListener onSwipeListener) {
        this.mOnSwipeListener = onSwipeListener;
    }

    public void setOnMenuStateChangeListener(OnMenuStateChangeListener onMenuStateChangeListener) {
        mOnMenuStateChangeListener = onMenuStateChangeListener;
    }

    public static interface OnMenuItemClickListener {
        boolean onMenuItemClick(int position, SwipeMenu menu, int index);
    }

    public static interface OnSwipeListener {
        void onSwipeStart(int position);

        void onSwipeEnd(int position);
    }

    public static interface OnMenuStateChangeListener {
        void onMenuOpen(int position);

        void onMenuClose(int position);
    }

    public void setSwipeDirection(int direction) {
        mDirection = direction;
    }

    /**
     * √•ÀÜ¬§√¶‚Äì¬≠√ß‚Äö¬π√•‚Ä°¬ª√§¬∫‚Äπ√§¬ª¬∂√¶Àú¬Ø√•ÔøΩ¬¶√•≈ì¬®√¶≈∏ÔøΩ√§¬∏¬™view√•‚Ä†‚Ä¶
     *
     * @param view
     * @param ev
     * @return
     */
    public static boolean inRangeOfView(View view, MotionEvent ev) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        int x = location[0];
        int y = location[1];
        if (ev.getRawX() < x || ev.getRawX() > (x + view.getWidth()) || ev.getRawY() < y || ev.getRawY() > (y + view.getHeight())) {
            return false;
        }
        return true;
    }
}
