package com.jxust.grade.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 成绩计算规则工具类
 * <p>
 * 总评成绩 = 平时成绩 × 平时比例 + 期末成绩 × 期末比例（保留1位小数，四舍五入）
 * 平时比例与期末比例按课程配置，以百分数保存，二者之和为 100
 * 等级：优秀(≥90)、良好(80-89.9)、中等(70-79.9)、及格(60-69.9)、不及格(<60)
 * 绩点（4.0制）：90-100=4.0，85-89.9=3.7，82-84.9=3.3，78-81.9=3.0，75-77.9=2.7，
 *               72-74.9=2.3，68-71.9=2.0，64-67.9=1.5，60-63.9=1.0，<60=0
 */
public final class ScoreUtil {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private ScoreUtil() {
    }

    public static BigDecimal calcTotal(BigDecimal usual, BigDecimal exam,
                                       BigDecimal usualRatio, BigDecimal examRatio) {
        if (usual == null || exam == null || usualRatio == null || examRatio == null) {
            return null;
        }
        return usual.multiply(usualRatio).add(exam.multiply(examRatio))
                .divide(HUNDRED, 1, RoundingMode.HALF_UP);
    }

    public static BigDecimal calcGradePoint(BigDecimal total) {
        if (total == null) {
            return null;
        }
        double t = total.doubleValue();
        double gp;
        if (t >= 90) {
            gp = 4.0;
        } else if (t >= 85) {
            gp = 3.7;
        } else if (t >= 82) {
            gp = 3.3;
        } else if (t >= 78) {
            gp = 3.0;
        } else if (t >= 75) {
            gp = 2.7;
        } else if (t >= 72) {
            gp = 2.3;
        } else if (t >= 68) {
            gp = 2.0;
        } else if (t >= 64) {
            gp = 1.5;
        } else if (t >= 60) {
            gp = 1.0;
        } else {
            gp = 0.0;
        }
        return BigDecimal.valueOf(gp).setScale(2, RoundingMode.HALF_UP);
    }

    public static String calcLevel(BigDecimal total) {
        if (total == null) {
            return null;
        }
        double t = total.doubleValue();
        if (t >= 90) {
            return "优秀";
        }
        if (t >= 80) {
            return "良好";
        }
        if (t >= 70) {
            return "中等";
        }
        if (t >= 60) {
            return "及格";
        }
        return "不及格";
    }
}
