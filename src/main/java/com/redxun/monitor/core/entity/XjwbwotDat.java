package com.redxun.monitor.core.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import java.io.Serializable;
import java.util.Date;


@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("xjwbwot_data")
public class XjwbwotDat implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 *序号
	 */
	private Integer xjwbwotDataid;
	/**
	 *广场id（租赁id）
	 */
	private Integer plazaid;
	/**
	 *广场名称
	 */
	private String plazaname;
	/**
	 *当日的巡检任务已完成数量
	 */
	private Integer xjDateYwc;
	/**
	 *当周的巡检任务已完成数量
	 */
	private Integer xjWeekYwc;
	/**
	 *当月的巡检任务已完成数量
	 */
	private Integer xjMonthYwc;
	/**
	 *当日的巡检任务未完成数量
	 */
	private Integer xjDateWwc;
	/**
	 *当周的巡检任务未完成数量
	 */
	private Integer xjWeekWwc;
	/**
	 *当月的巡检任务未完成数量
	 */
	private Integer xjMonthWwc;
	/**
	 *当日的维保任务已完成数量
	 */
	private Integer wbDateYwc;
	/**
	 *当周的维保任务已完成数量
	 */
	private Integer wbWeekYwc;
	/**
	 *当月的维保任务已完成数量
	 */
	private Integer wbMonthYwc;
	/**
	 *当日的维保任务未完成数量
	 */
	private Integer wbDateWwc;
	/**
	 *当周的维保任务未完成数量
	 */
	private Integer wbWeekWwc;
	/**
	 *当月的维保任务未完成数量
	 */
	private Integer wbMonthWwc;
	/**
	 *当日的工单已完成数量
	 */
	private Integer woDateYwc;
	/**
	 *当周的工单已完成数量
	 */
	private Integer woWeekYwc;
	/**
	 *当月的工单已完成数量
	 */
	private Integer woMonthYwc;
	/**
	 *当日的工单未完成数量
	 */
	private Integer woDateWwc;
	/**
	 *当周的工单未完成数量
	 */
	private Integer woWeekWwc;
	/**
	 *当月的工单未完成数量
	 */
	private Integer woMonthWwc;
	/**
	 *更新时间
	 */
	private Date changedate;
}

