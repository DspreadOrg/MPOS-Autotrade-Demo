package co.dspread.demoui.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Criteria;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.util.Log;
import android.widget.Toast;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import androidx.annotation.NonNull;

public class LocationUtils {
    private LocationManager locationManager;
    static LocationUtils locationUtils;
    private GPSLocationlistener event;

    public static LocationUtils getInstance() {
        if (locationUtils == null) {
            locationUtils = new LocationUtils();
        }
        return locationUtils;
    }

    public ArrayList<String> getLocations(Context context) {
        ArrayList<String> strings = new ArrayList<>();
        if (!isOPenGPS(context)) {
            Toast.makeText(context, "Location not enabled, unable to obtain geographic location", Toast.LENGTH_SHORT).show();
            return strings;
        }

        String strLocation = "";
        DecimalFormat df = new DecimalFormat("#####0.0000");
        if (!checkPermission(context, permission.ACCESS_COARSE_LOCATION)) {
            Toast.makeText(context, "Location permission disabled, unable to obtain geographic location", Toast.LENGTH_SHORT).show();
        }
        try {
            locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            Criteria criteria = new Criteria();
            criteria.setAltitudeRequired(true);
            criteria.setBearingRequired(true);
            criteria.setCostAllowed(false);
            String provider = locationManager.getBestProvider(criteria, false);
            Log.e("wqs", "Location Provider is " + provider);

            @SuppressLint("MissingPermission")
            Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    Log.w("wqs", "location: " + location.getLatitude() + "---" + location.getLongitude());
                    if (location != null) {
                        String address = convertAddress(context, location.getLatitude(), location.getLongitude());

                        Log.w("wqs", "location: " + address);
                        event.getLocation(location.getLatitude(), location.getLongitude());
                        event.getAddress(address);
                    }
                }
            });


            // strings.add(strLocation);
            //strings.add(location.getLatitude() + "/" + location.getLongitude());

        } catch (SecurityException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return strings;
    }

    public String convertAddress(Context context, double latitude, double longitude) {
        Geocoder mGeocoder = new Geocoder(context, Locale.getDefault());
        StringBuilder mStringBuilder = new StringBuilder();

        try {
            List<Address> mAddresses = mGeocoder.getFromLocation(latitude, longitude, 1);
            if (!mAddresses.isEmpty()) {
                Address address = mAddresses.get(0);
                mStringBuilder.append(address.getLocality()).append(address.getThoroughfare());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return mStringBuilder.toString();
    }

    private boolean checkPermission(Context context, permission permName) {
        int perm = context.checkCallingOrSelfPermission("android.permission." + permName.toString());
        return perm == PackageManager.PERMISSION_GRANTED;
    }

    private enum permission {
        ACCESS_COARSE_LOCATION,
        ACCESS_FINE_LOCATION
    }

    private boolean isOPenGPS(final Context context) {
        LocationManager locationManager
                = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        // GPS定位
        boolean gps = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        // 网络服务定位
        boolean network = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        if (gps || network) {
            return true;
        }
        return false;
    }

    public interface GPSLocationlistener {
        void getLocation(double lat, double lnt);

        void getAddress(String address);
    }

    public void setGPSLocationListener(GPSLocationlistener l) {

        this.event = l;

    }
}