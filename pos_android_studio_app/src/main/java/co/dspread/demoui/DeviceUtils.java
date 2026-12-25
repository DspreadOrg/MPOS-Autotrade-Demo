//package co.dspread.demoui;
//
//import android.content.Context;
//import android.content.pm.ApplicationInfo;
//import android.content.pm.PackageInfo;
//import android.content.pm.PackageManager;
//
//import com.dspread.print.util.TRACE;
//
//public class DeviceUtils {
//
//    public static boolean isAppInstalled(String packageName) {
//        Context context = ContextUtil.getGlobalApplicationContext();
//        PackageManager packageManager = context.getPackageManager();
//        try {
//            packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES);
//            com.dspread.print.util.TRACE.d("[PrinterManager] isAppInstalled ");
//            return true;
//        } catch (PackageManager.NameNotFoundException e) {
//            TRACE.d("not found pacakge == " + e.toString());
//            return false;
//        }
//    }
//
//    public static final String UART_AIDL_SERVICE_APP_PACKAGE_NAME = "com.dspread.sdkservice";//新架构的service包名
//
//    public static final String UART_SERVICE_APP_PACKAGE_NAME = "com.dspread.spdaemon";
//    public static boolean isRunningService(Context context, String packageName) {
//        boolean isAppRunning = false;
//        PackageManager pm = context.getPackageManager();
//        for (PackageInfo lp : pm.getInstalledPackages(0)) {
//            if (((ApplicationInfo.FLAG_SYSTEM & lp.applicationInfo.flags) == 1)
//                    && ((ApplicationInfo.FLAG_UPDATED_SYSTEM_APP & lp.applicationInfo.flags) == 0)
//                    && ((ApplicationInfo.FLAG_STOPPED & lp.applicationInfo.flags) == 0)) {
//                if (lp.packageName.equals(packageName)) {
//                    isAppRunning = true;
//                    break;
//                }
//            }
//        }
//        return isAppRunning;
//    }
//}
