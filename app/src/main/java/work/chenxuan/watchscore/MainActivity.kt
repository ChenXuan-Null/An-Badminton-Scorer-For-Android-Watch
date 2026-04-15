package work.chenxuan.watchscore
import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.os.VibrationEffect
import android.os.VibratorManager
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

/**
 * 羽毛球计分应用主界面
 * 支持表冠旋转调节分数，长按切换焦点
 */
class MainActivity : Activity() {

    // 视图元素
    private lateinit var myScoreText: TextView
    private lateinit var opponentScoreText: TextView
    private lateinit var totalMyScoreText: TextView
    private lateinit var totalOpponentScoreText: TextView
    private lateinit var myScoreContainer: View
    private lateinit var opponentScoreContainer: View
    private lateinit var totalScoreContainer: View
    private lateinit var btnEndMatch: Button
    private lateinit var btnEndDay: Button

    // 分数管理器
    private lateinit var scoreManager: ScoreManager

    // 震动器 (使用旧版Vibrator以保证兼容性)
    private var vibrator: android.os.Vibrator? = null

    // 当前焦点区域: 0=我方, 1=对方, null=无焦点
    private var currentFocus: Int? = 0
    
    // GestureDetector用于检测双击
    private lateinit var gestureDetector: GestureDetector

    // 滚动累积器 - 用于控制滚动速度
    private var rotationAccumulator = 0f
    private val ROTATION_THRESHOLD = 75.0f  // 累积到这个值才改变分数（约一圈）
    
    // 上次分数变化时间，用于时间防抖
    private var lastScoreChangeTime = 0L
    private val MIN_TIME_BETWEEN_CHANGES = 500L  // 最小间隔100ms


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 初始化震动器 (使用兼容方式)
        vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
        }
        
        android.util.Log.d("WatchScore", "震动器初始化: ${if (vibrator != null) "成功" else "失败"}")



        // 初始化视图
        initViews()

        // 初始化分数管理器
        scoreManager = ScoreManager(this)

        // 加载保存的分数
        updateScoreDisplay()

        // 设置焦点和按键监听
        setupFocusAndKeyListeners()
        
        // 初始化GestureDetector用于双击检测
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                handleDoubleTap(e)
                return true
            }
        })
    }
    
    /**
     * 处理双击事件 - 双击大比分区域取消焦点
     */
    private fun handleDoubleTap(e: MotionEvent) {
        // 只有当前有焦点时才取消
        if (currentFocus != null) {
            currentFocus = null
            updateFocusVisual()
            performCancelFocusVibration()
            android.util.Log.d("WatchScore", "双击大比分区域取消焦点")
        }
    }


    private fun initViews() {
        myScoreText = findViewById(R.id.my_score)
        opponentScoreText = findViewById(R.id.opponent_score)
        totalMyScoreText = findViewById(R.id.total_my_score)
        totalOpponentScoreText = findViewById(R.id.total_opponent_score)
        myScoreContainer = findViewById(R.id.my_score_container)
        opponentScoreContainer = findViewById(R.id.opponent_score_container)
        totalScoreContainer = findViewById(R.id.total_score_container)
        btnEndMatch = findViewById(R.id.btn_end_match)
        btnEndDay = findViewById(R.id.btn_end_day)

        // 初始焦点在我方
        updateFocusVisual()
    }

    /**
     * 设置焦点和按键监听 - 支持表冠
     */
    private fun setupFocusAndKeyListeners() {
        // 我方分数区域 - 长按选中
        myScoreContainer.setOnLongClickListener {
            currentFocus = 0
            updateFocusVisual()
            true
        }

        // 对方分数区域 - 长按选中
        opponentScoreContainer.setOnLongClickListener {
            currentFocus = 1
            updateFocusVisual()
            true
        }
        
        // 大比分区域 - 双击取消焦点
        totalScoreContainer.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }

        // 按钮点击
        btnEndMatch.setOnClickListener { showEndMatchDialog() }
        btnEndDay.setOnClickListener { showEndDayDialog() }
    }

    /**
     * 更新分数显示
     */
    private fun updateScoreDisplay() {
        myScoreText.text = scoreManager.myCurrentScore.toString()
        opponentScoreText.text = scoreManager.opponentCurrentScore.toString()
        totalMyScoreText.text = scoreManager.myTotalScore.toString()
        totalOpponentScoreText.text = scoreManager.opponentTotalScore.toString()
    }

    /**
     * 更新焦点视觉效果 - 只有两个焦点区域
     */
    private fun updateFocusVisual() {
        myScoreContainer.isSelected = (currentFocus == 0)
        opponentScoreContainer.isSelected = (currentFocus == 1)
    }

    /**
     * 处理表冠旋转事件 - 使用通用MotionEvent
     */
    override fun onGenericMotionEvent(event: MotionEvent?): Boolean {
        event?.let {
            // 检查是否是滚动事件（表冠旋转会产生滚动事件）
            if (it.action == MotionEvent.ACTION_SCROLL) {
                // 获取滚动值 - 尝试多个可能的轴
                var delta = it.getAxisValue(MotionEvent.AXIS_SCROLL)
                
                // 如果主轴没有值，尝试VSCROLL
                if (delta == 0f) {
                    delta = it.getAxisValue(MotionEvent.AXIS_VSCROLL)
                }
                
                // 如果还是没有值，尝试使用历史值
                if (delta == 0f && it.historySize > 0) {
                    delta = it.getHistoricalAxisValue(MotionEvent.AXIS_SCROLL, 0)
                    if (delta == 0f) {
                        delta = it.getHistoricalAxisValue(MotionEvent.AXIS_VSCROLL, 0)
                    }
                }
                
                if (delta != 0f) {
                    handleCrownRotation(delta)
                    return true
                }
            }
        }
        return super.onGenericMotionEvent(event)
    }

    /**
     * 处理表冠旋转 - 使用累积器控制速度
     */
    private fun handleCrownRotation(delta: Float) {
        // 如果没有焦点，不响应表冠旋转
        if (currentFocus == null) {
            android.util.Log.d("WatchScore", "无焦点，忽略表冠旋转")
            return
        }
        
        val currentTime = System.currentTimeMillis()
        
        // 累积旋转值
        rotationAccumulator += kotlin.math.abs(delta)


        // 只有累积超过阈值才改变分数，并且要满足时间间隔
        if (rotationAccumulator >= ROTATION_THRESHOLD) {
            // 检查时间间隔
            if (currentTime - lastScoreChangeTime < MIN_TIME_BETWEEN_CHANGES) {
                android.util.Log.d("WatchScore", "时间防抖，跳过分数变化")
                return
            }
            
            lastScoreChangeTime = currentTime
            
            // 根据累积方向决定是加分还是减分
            // 如果delta > 0 是加分，delta < 0 是减分
            val isIncrement = delta < 0
            
            when (currentFocus) {
                0 -> { // 我方
                    if (isIncrement) {
                        scoreManager.incrementMyScore()
                        android.util.Log.d("WatchScore", "我方加分，当前分数=${scoreManager.myCurrentScore}")
                        performIncrementVibration()
                    } else {
                        scoreManager.decrementMyScore()
                        android.util.Log.d("WatchScore", "我方减分，当前分数=${scoreManager.myCurrentScore}")
                        performDecrementVibration()
                    }
                    updateScoreDisplay()
                }
                1 -> { // 对方
                    if (isIncrement) {
                        scoreManager.incrementOpponentScore()
                        android.util.Log.d("WatchScore", "对方加分，当前分数=${scoreManager.opponentCurrentScore}")
                        performIncrementVibration()
                    } else {
                        scoreManager.decrementOpponentScore()
                        android.util.Log.d("WatchScore", "对方减分，当前分数=${scoreManager.opponentCurrentScore}")
                        performDecrementVibration()
                    }
                    updateScoreDisplay()
                }
            }

            // 重置累积器，但保留余数
            rotationAccumulator = rotationAccumulator % ROTATION_THRESHOLD
        }
    }


    
    /**
     * 执行震动 - 统一点振动效果
     */
    private fun performVibration() {
        try {
            vibrator?.let { v ->
                if (v.hasVibrator()) {
                    // 50ms单次点震动
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        val effect = VibrationEffect.createOneShot(50, 255)
                        v.vibrate(effect)
                    } else {
                        @Suppress("DEPRECATION")
                        v.vibrate(50)
                    }
                    android.util.Log.d("WatchScore", "震动已触发")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("WatchScore", "震动失败: ${e.message}")
        }
    }

    /**
     * 执行加分震动 - 使用统一点振动
     */
    private fun performIncrementVibration() {
        performVibration()
    }

    /**
     * 执行减分震动 - 使用统一点振动
     */
    private fun performDecrementVibration() {
        performVibration()
    }
    
    /**
     * 执行取消焦点震动 - 使用两次短震动，与加减分不同
     */
    private fun performCancelFocusVibration() {
        try {
            vibrator?.let { v ->
                if (v.hasVibrator()) {
                    // 两次短震动，间隔100ms
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        // 使用WAVEFORM模式：30ms震动 + 100ms间隔 + 30ms震动
                        val timings = longArrayOf(0, 30, 100, 30)
                        val amplitudes = intArrayOf(0, 200, 0, 200)
                        val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
                        v.vibrate(effect)
                    } else {
                        @Suppress("DEPRECATION")
                        // 老版本：30ms震动 + 100ms延迟 + 30ms震动
                        val pattern = longArrayOf(0, 30, 100, 30)
                        v.vibrate(pattern, -1)
                    }
                    android.util.Log.d("WatchScore", "取消焦点震动已触发")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("WatchScore", "取消焦点震动失败: ${e.message}")
        }
    }




    /**
     * 显示结束本场对话框
     */

    private fun showEndMatchDialog() {
        val result = scoreManager.endCurrentMatch()
        updateScoreDisplay()

        val message = when (result) {
            1 -> getString(R.string.winner_my)
            2 -> getString(R.string.winner_opponent)
            else -> getString(R.string.draw)
        }

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    /**
     * 显示重置分数确认对话框
     */
    private fun showEndDayDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_end_day_title)
            .setMessage(R.string.dialog_end_day_message)
            .setPositiveButton(R.string.dialog_confirm) { _, _ ->
                scoreManager.resetAllScores()
                updateScoreDisplay()
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // 恢复分数显示
        updateScoreDisplay()
    }

    override fun onPause() {
        super.onPause()
        // 分数已自动保存到 SharedPreferences
    }
}
