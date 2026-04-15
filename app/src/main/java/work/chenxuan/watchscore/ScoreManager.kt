package work.chenxuan.watchscore

import android.content.Context
import android.content.SharedPreferences

/**
 * 分数管理器 - 负责数据的持久化和分数逻辑处理
 */
class ScoreManager(context: Context) {

    companion object {
        private const val PREFS_NAME = "score_prefs"
        
        // Keys
        private const val KEY_MY_CURRENT_SCORE = "my_current_score"
        private const val KEY_OPPONENT_CURRENT_SCORE = "opponent_current_score"
        private const val KEY_MY_TOTAL_SCORE = "my_total_score"
        private const val KEY_OPPONENT_TOTAL_SCORE = "opponent_total_score"
        private const val KEY_LAST_DATE = "last_date"
        
        const val MAX_SCORE = 30
    }
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    // 当前比赛分数
    var myCurrentScore: Int
        get() = prefs.getInt(KEY_MY_CURRENT_SCORE, 0)
        set(value) = prefs.edit().putInt(KEY_MY_CURRENT_SCORE, value.coerceIn(0, MAX_SCORE)).apply()
    
    var opponentCurrentScore: Int
        get() = prefs.getInt(KEY_OPPONENT_CURRENT_SCORE, 0)
        set(value) = prefs.edit().putInt(KEY_OPPONENT_CURRENT_SCORE, value.coerceIn(0, MAX_SCORE)).apply()
    
    // 大比分
    var myTotalScore: Int
        get() = prefs.getInt(KEY_MY_TOTAL_SCORE, 0)
        set(value) = prefs.edit().putInt(KEY_MY_TOTAL_SCORE, value.coerceAtLeast(0)).apply()
    
    var opponentTotalScore: Int
        get() = prefs.getInt(KEY_OPPONENT_TOTAL_SCORE, 0)
        set(value) = prefs.edit().putInt(KEY_OPPONENT_TOTAL_SCORE, value.coerceAtLeast(0)).apply()
    
    // 上次记录的日期
    var lastDate: String
        get() = prefs.getString(KEY_LAST_DATE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_LAST_DATE, value).apply()
    
    /**
     * 增加我方分数
     */
    fun incrementMyScore(): Int {
        if (myCurrentScore < MAX_SCORE) {
            myCurrentScore++
        }
        return myCurrentScore
    }
    
    /**
     * 减少我方分数
     */
    fun decrementMyScore(): Int {
        if (myCurrentScore > 0) {
            myCurrentScore--
        }
        return myCurrentScore
    }
    
    /**
     * 增加对方分数
     */
    fun incrementOpponentScore(): Int {
        if (opponentCurrentScore < MAX_SCORE) {
            opponentCurrentScore++
        }
        return opponentCurrentScore
    }
    
    /**
     * 减少对方分数
     */
    fun decrementOpponentScore(): Int {
        if (opponentCurrentScore > 0) {
            opponentCurrentScore--
        }
        return opponentCurrentScore
    }
    
    /**
     * 结束本场 - 自动判断胜负并更新大比分
     * @return 0: 平局, 1: 我方获胜, 2: 对方获胜
     */
    fun endCurrentMatch(): Int {
        val result = when {
            myCurrentScore > opponentCurrentScore -> 1  // 我方获胜
            myCurrentScore < opponentCurrentScore -> 2  // 对方获胜
            else -> 0  // 平局
        }
        
        when (result) {
            1 -> myTotalScore++
            2 -> opponentTotalScore++
        }
        
        // 重置当前比分
        myCurrentScore = 0
        opponentCurrentScore = 0
        
        return result
    }
    
    /**
     * 今天结束 - 清空所有分数
     */
    fun endDay() {
        myCurrentScore = 0
        opponentCurrentScore = 0
        myTotalScore = 0
        opponentTotalScore = 0
        lastDate = getCurrentDate()
    }
    
    /**
     * 重置所有分数 - 将当前分数和大比分都置为0
     * 不更新lastDate，因为只是简单重置分数
     * 使用单个事务确保原子性
     */
    fun resetAllScores() {
        prefs.edit()
            .putInt(KEY_MY_CURRENT_SCORE, 0)
            .putInt(KEY_OPPONENT_CURRENT_SCORE, 0)
            .putInt(KEY_MY_TOTAL_SCORE, 0)
            .putInt(KEY_OPPONENT_TOTAL_SCORE, 0)
            .apply()
    }
    
    /**
     * 检查是否是同一天
     */
    fun isSameDay(): Boolean {
        val today = getCurrentDate()
        return lastDate == today
    }
    
    /**
     * 获取当前日期字符串
     */
    private fun getCurrentDate(): String {
        val calendar = java.util.Calendar.getInstance()
        return "${calendar.get(java.util.Calendar.YEAR)}-${calendar.get(java.util.Calendar.MONTH) + 1}-${calendar.get(java.util.Calendar.DAY_OF_MONTH)}"
    }
    
    /**
     * 加载数据时检查是否需要重置（同一天不重置）
     */
    fun checkAndLoadData() {
        if (!isSameDay()) {
            // 新的一天，重置当前比分但保留大比分
            myCurrentScore = 0
            opponentCurrentScore = 0
        }
    }
}