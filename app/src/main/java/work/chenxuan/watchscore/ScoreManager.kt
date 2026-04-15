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
     * 重置所有分数 - 将当前分数和大比分都置为0
     */
    fun resetAllScores() {
        prefs.edit()
            .putInt(KEY_MY_CURRENT_SCORE, 0)
            .putInt(KEY_OPPONENT_CURRENT_SCORE, 0)
            .putInt(KEY_MY_TOTAL_SCORE, 0)
            .putInt(KEY_OPPONENT_TOTAL_SCORE, 0)
            .apply()
    }
}
