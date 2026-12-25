package co.dspread.demoui;

import android.util.Log;

public class TRACE {

	public static String NEW_LINE = System.getProperty("line.separator");

	private static String AppName = "POS_APP";

	private static Boolean isTesting = true;


	/**
	 * 分段打印出较长log文本
	 * @param log        原log文本
	 * @param showCount  规定每段显示的长度（最好不要超过eclipse限制长度）
	 */
	public static void showLogCompletion(String tag,String log,int showCount) {
		if (log.length() > showCount) {
			String show = log.substring(0, showCount);
//			System.out.println(show);
			Log.i(tag, show + "");
			if ((log.length() - showCount) > showCount) {//剩下的文本还是大于规定长度
				String partLog = log.substring(showCount, log.length());
				showLogCompletion(tag,partLog, showCount);
			} else {
				String surplusLog = log.substring(showCount, log.length());
//				System.out.println(surplusLog);
				Log.i(tag, surplusLog + "");
			}

		} else {
//			System.out.println(log);
			Log.i(tag, log + "");
		}
	}
	public static void i(String string) {
		if (isTesting) {
			Log.i(AppName, string);
		}
	}
 
	public static void w(String string) {
		if (isTesting) {
			Log.e(AppName, string);
		}
	}

	public static void e(Exception exception) {
		if (isTesting) {
			Log.e(AppName, exception.toString());
		}
	}

	public static void d(String string) {
		if (isTesting) {
			Log.d(AppName, string);
		}
	}

	public static void a(int num) {
		if (isTesting) {
			Log.d(AppName, Integer.toString(num));
		}
	}

	public static void b(String tag, String msg) {
		if (tag == null || tag.length() == 0
				|| msg == null || msg.length() == 0)
			return;

		int segmentSize = 3 * 1024;
		long length = msg.length();
		if (length <= segmentSize ) {// 长度小于等于限制直接打印
			Log.d(tag, msg);
		}else {
			while (msg.length() > segmentSize ) {// 循环分段打印日志
				String logContent = msg.substring(0, segmentSize );
				msg = msg.replace(logContent, "");
				Log.d(tag, logContent);
			}
			Log.d(tag, msg);// 打印剩余日志
		}
	}


}