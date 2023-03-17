package com.kombicar;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.CookieSyncManager;
import android.webkit.GeolocationPermissions;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.widget.ProgressBar;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.messaging.FirebaseMessaging;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import android.widget.Button;
import android.widget.RelativeLayout;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = MainActivity.class.getSimpleName();
    private WebView webView;
    final private int REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS = 124;
    private int webViewPreviousState;
    private final int PAGE_STARTED = 0x1;
    private final int PAGE_REDIRECTED = 0x2;
    private String token = "initial";
    private String urlRedirect;
    private ProgressBar spinner;

    private ProgressBar internetLayout;
    private RelativeLayout noInternetLayout;
    private Button tryAgainButton;
    private String globalUrl = "https://www.kombicar.com";
    private String baseUrl = "https://www.kombicar.com";

    private static final int INPUT_FILE_REQUEST_CODE = 1;
    private static final int FILECHOOSER_RESULTCODE = 1;
    private static final int REQUEST = 112;
    private static final int REQUEST_EXTERNAL_STORAGE = 1;

    private static String[] PERMISSIONS_STORAGE = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA
    };

    int PERMISSION_ALL = 1;

    private ValueCallback<Uri> mUploadMessage;
    private Uri mCapturedImageURI = null;
    private ValueCallback<Uri[]> mFilePathCallback;
    private String mCameraPhotoPath;

    public static boolean hasPermissions(Context context, String... permissions) {

        if (context != null && permissions != null) {
            for (String permission : permissions) {
                if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //setTheme(R.style.AppTheme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Intent i = getIntent();
        spinner = (ProgressBar)findViewById(R.id.progressBar);
        noInternetLayout = (RelativeLayout)findViewById(R.id.noInternetLayout);
        tryAgainButton = (Button) findViewById(R.id.try_again_button);


        if(!hasPermissions(MainActivity.this, PERMISSIONS_STORAGE)){
            ActivityCompat.requestPermissions(this, PERMISSIONS_STORAGE, PERMISSION_ALL);
        }


        tryAgainButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               if(isConnected()){
                   Toast.makeText(MainActivity.this, "Reconectando", Toast.LENGTH_SHORT).show();
                   noInternetLayout.setVisibility(webView.GONE);
                   tryAgainButton.setVisibility(webView.GONE);
//                   webView.loadUrl(globalUrl);
                   loadUrl(globalUrl);
                   webView.setVisibility(webView.VISIBLE);

               }else{
                   Toast.makeText(MainActivity.this, "Sin conexión", Toast.LENGTH_SHORT).show();
                   noInternetLayout.setVisibility(webView.VISIBLE);
                   tryAgainButton.setVisibility(webView.VISIBLE);
                   webView.setVisibility(webView.GONE);
               }
            }
        });

        Bundle extras = i.getExtras();
        if (extras != null) {
            for (String key : extras.keySet()) {
                Object value = extras.get(key);
                Log.d("Param-->", "Extras received at onCreate:  Key: " + key + " Value: " + value);
            }
            String title = extras.getString("title");
            String message = extras.getString("body");
            if (message!=null && message.length()>0) {
                getIntent().removeExtra("body");
                Log.d("Param-->", "Deberia llamar a otra url");
//                showNotificationInADialog(title, message);
            }
        }

        webView = (WebView)findViewById(R.id.webview);
        webView.clearCache(true);

        if (Build.VERSION.SDK_INT >= 23) {
            // Marshmallow+ Permission APIs
            fuckMarshMallow();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            if (0 != (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE)) {
                WebView.setWebContentsDebuggingEnabled(true);
            }
        }

        webView.setInitialScale(1);

        //improve webview performance

        webView.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);
        webView.setScrollbarFadingEnabled(false);

        webView.getSettings().setJavaScriptCanOpenWindowsAutomatically(true);
//        webView.getSettings().setBuiltInZoomControls(true);
        webView.setWebViewClient(new GeoWebViewClient());

        // Below required for geolocation
        webView.getSettings().setGeolocationEnabled(true);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setPluginState(WebSettings.PluginState.OFF);
//        webView.getSettings().setPluginState(WebSettings.PluginState.ON);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setDatabaseEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setUserAgentString(this.webView.getSettings().getUserAgentString() +
                " " + getString(R.string.user_agent_suffix));

        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setSupportZoom(true);
        webView.setWebChromeClient(new GeoWebChromeClient());

        webView.getSettings().setGeolocationDatabasePath(getFilesDir().getPath());

        CookieSyncManager.createInstance(webView.getContext());

        FirebaseMessaging.getInstance().setAutoInitEnabled(true);

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                            return;
                        }
                        // Get new FCM registration token
                        token = task.getResult();
                        // Log and toast
//                        String msg = getString(R.string.msg_token_fmt, token);
                        Log.d(TAG, token);
                        Log.d(TAG, "Token firebase");
//                        Toast.makeText(MainActivity.this, token, Toast.LENGTH_SHORT).show();
//                        System.out.println(token);

//                        webView.postDelayed(new Runnable() {
//                            @Override
//                            public void run() {
                                Bundle extras = getIntent().getExtras();
                                Boolean isExtras = extras != null;

                                if(!isExtras) {
                                    String url = baseUrl + "?registrationToken=" + token;
                                    globalUrl = url;
                                    Log.d(TAG, url);
//                                    webView.loadUrl(url);
                                    loadUrl(url);
                                }else {
                                    String urlRedirect = baseUrl + "?registrationToken=" + token;

                                    String urlFromBrowser = extras.getString("url");

                                    if(urlFromBrowser != null) {
                                        String extraUrl = extras.getString("url");
                                        urlRedirect = extraUrl + "?registrationToken="+token;
                                        Log.d("Param Message-->", urlRedirect);
                                    }

                                    if (urlFromBrowser == null || urlFromBrowser.length()==0) {
                                        String extraUrl = extras.getString("url");
                                        urlRedirect = extraUrl + "?registrationToken="+token;
                                    }

                                    Log.d("Param URL-->", urlRedirect);

                                    globalUrl = urlRedirect;
//                                    webView.loadUrl(urlRedirect);

                                    loadUrl(urlRedirect);
                                }

//                              String url = "http://10.0.2.2?registratioToken="+token;



//                            }
//                        }, 2000);
                    }
                });





    }

    private void loadUrl(String url) {

        Boolean isUrlValid = url.startsWith("https://kombicar.com") ||
                url.startsWith("https://pay.payphonetodoesposible.com");

        Log.i(TAG, "Loading url... " + url);

        if(isUrlValid) {
            webView.loadUrl(url);
        } else{
            String urlToLoad = baseUrl + "?registrationToken=" + token;
            webView.loadUrl(urlToLoad);
        }
    }


    public class GeoWebChromeClient extends WebChromeClient {

        @Override
        public void onPermissionRequest(final PermissionRequest request)
        {
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
            {
                request.grant(request.getResources());
            }
        }



        @Override
        public void onGeolocationPermissionsShowPrompt(final String origin, final GeolocationPermissions.Callback callback) {
            callback.invoke(origin, true, false);
            /*
            Log.i(TAG, "onGeolocationPermissionsShowPrompt()");

            final boolean remember = false;
            AlertDialog.Builder builder = new AlertDialog.Builder(webView.getContext());
            builder.setTitle("Localización");
            builder.setMessage("A Kombicar le gustaría usar tu ubicación actual")
                    .setCancelable(true).setPositiveButton("Permitir", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int id) {
                    // origin, allow, remember
                    callback.invoke(origin, true, remember);
                }
            }).setNegativeButton("Denegar", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int id) {
                    // origin, allow, remember
                    callback.invoke(origin, false, remember);
                }
            });
            AlertDialog alert = builder.create();
            alert.show();
            */


        }
        // For Android 5.0
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> filePath, FileChooserParams fileChooserParams) {
            // Double check that we don't have any existing callbacks
            if (mFilePathCallback != null) {
                mFilePathCallback.onReceiveValue(null);
            }
            mFilePathCallback = filePath;

            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

            if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                // Create the File where the photo should go
                File photoFile = null;

                try {
                    photoFile = createImageFile();
                    takePictureIntent.putExtra("PhotoPath", mCameraPhotoPath);
                } catch (IOException ex) {
                    // Error occurred while creating the File
                    Log.e(TAG, "Unable to create Image File", ex);
                    Toast.makeText(getApplicationContext(), "activity :" + ex,
                            Toast.LENGTH_LONG).show();
                }
                // Continue only if the File was successfully created
                if (photoFile != null) {
                    mCameraPhotoPath = "file:" + photoFile.getAbsolutePath();
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT,
                            Uri.fromFile(photoFile));
                } else {
                    takePictureIntent = null;
                }
            }

            Intent contentSelectionIntent = new Intent(Intent.ACTION_GET_CONTENT);
            contentSelectionIntent.addCategory(Intent.CATEGORY_OPENABLE);
            contentSelectionIntent.setType("image/*");
            Intent[] intentArray;

            if (takePictureIntent != null) {
                intentArray = new Intent[]{takePictureIntent};
            } else {
                intentArray = new Intent[0];
            }

            Intent chooserIntent = new Intent(Intent.ACTION_CHOOSER);
            chooserIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            chooserIntent.putExtra(Intent.EXTRA_INTENT, contentSelectionIntent);
            chooserIntent.putExtra(Intent.EXTRA_TITLE, "Image Chooser");
            chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, intentArray);
            startActivityForResult(chooserIntent, INPUT_FILE_REQUEST_CODE);

            return true;
        }

        // openFileChooser for Android 3.0+
        public void openFileChooser(ValueCallback<Uri> uploadMsg, String acceptType) {
            mUploadMessage = uploadMsg;
            // Create AndroidExampleFolder at sdcard
            // Create AndroidExampleFolder at sdcard
            File imageStorageDir = new File(
                    Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_PICTURES)
                    , "AndroidExampleFolder");

            if (!imageStorageDir.exists()) {
                // Create AndroidExampleFolder at sdcard
                imageStorageDir.mkdirs();
            }

            // Create camera captured image file path and name
            File file = new File(
                    imageStorageDir + File.separator + "IMG_"
                            + String.valueOf(System.currentTimeMillis())
                            + ".jpg");

            mCapturedImageURI = Uri.fromFile(file);

            // Camera capture image intent
            final Intent captureIntent = new Intent(
                    android.provider.MediaStore.ACTION_IMAGE_CAPTURE);

            captureIntent.putExtra(MediaStore.EXTRA_OUTPUT, mCapturedImageURI);

            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");

            // Create file chooser intent
            Intent chooserIntent = Intent.createChooser(i, "Image Chooser");
            // Set camera intent to file chooser
            chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS
                    , new Parcelable[]{captureIntent});
            // On select image call onActivityResult method of activity
            startActivityForResult(chooserIntent, FILECHOOSER_RESULTCODE);
        }

        // openFileChooser for Android < 3.0
        public void openFileChooser(ValueCallback<Uri> uploadMsg) {
            openFileChooser(uploadMsg, "");
        }

        //openFileChooser for other Android versions
        public void openFileChooser(ValueCallback<Uri> uploadMsg,
                                    String acceptType,
                                    String capture) {
            openFileChooser(uploadMsg, acceptType);
        }
    }

    /**
     * WebViewClient subclass loads all hyperlinks in the existing WebView
     */
    public class GeoWebViewClient extends WebViewClient {

        @Override
        public void onReceivedSslError(WebView view, final SslErrorHandler handler, SslError er) {
            final AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            //builder.setMessage(R.string.nonotification_error_ssl_cert_invalid);
            builder.setMessage("Error con el certificado SSL");
            builder.setPositiveButton("continue", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    handler.proceed();
                }
            });
            builder.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    handler.cancel();
                }
            });
            final AlertDialog dialog = builder.create();
            dialog.show();
        }


        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            // When user clicks a hyperlink, load in the existing WebView
            Map<String, String> extraHeaders = new HashMap<String, String>();
            extraHeaders.put("Referer", "https://pay.payphonetodoesposible.com/api/button/Prepare");

            Boolean isUrlValid = url.startsWith("https://kombicar.com") ||
                    url.startsWith("https://pay.payphonetodoesposible.com");

            Boolean isWpp = url.startsWith("https://wa.me/")  || url.startsWith("https://api.whatsapp.com/send/");

            Log.e(TAG, "isWpp" + isWpp);

            Log.e(TAG, "ShouldOverride... " + url);

            if(isUrlValid || isWpp) {
                view.loadUrl(url, extraHeaders);
            } else{
                view.loadUrl(globalUrl, extraHeaders);
            }
            return true;

        }



        @TargetApi(Build.VERSION_CODES.N)
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            final String url = request.getUrl().toString();

            if(url.startsWith("tel:") || url.startsWith("whatsapp:")) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                startActivity(intent);

                return true;
            }

            return this.shouldOverrideUrlLoading(view, url);
        }

        Dialog loadingDialog = new Dialog(webView.getContext());

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            webViewPreviousState = PAGE_STARTED;

//            if (loadingDialog == null || !loadingDialog.isShowing())
//                loadingDialog = ProgressDialog.show(webView.getContext(), "",
//                        "Cargando, espere por favor", true, true,
//                        new DialogInterface.OnCancelListener() {
//
//                            @Override
//                            public void onCancel(DialogInterface dialog) {
//                                // do something
//                            }
//                        });
//
//            loadingDialog.setCancelable(false);
        }


        @RequiresApi(api = Build.VERSION_CODES.M)
        @Override
        public void onReceivedError(WebView view, WebResourceRequest request,
                                    WebResourceError error) {

            if (isConnected()) {
//                final Snackbar snackBar = Snackbar.make(view, "onReceivedError : " + error.getDescription(), Snackbar.LENGTH_INDEFINITE);
//                snackBar.setAction("Recargando", new View.OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        webView.loadUrl("javascript:window.location.reload( true )");
//                    }
//                });
//                snackBar.show();
                noInternetLayout.setVisibility(view.GONE);
                view.setVisibility(view.VISIBLE);
            } else {

//                final Snackbar snackBar = Snackbar.make(view, "Sin conexión a internet ", Snackbar.LENGTH_INDEFINITE);
//                snackBar.setAction("Activar datos", new View.OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        startActivityForResult(new Intent(Settings.ACTION_WIRELESS_SETTINGS), 0);
//                        webView.loadUrl("javascript:window.location.reload( true )");
//                        snackBar.dismiss();
//                    }
//                });
//                snackBar.show();

                noInternetLayout.setVisibility(view.VISIBLE);
                view.setVisibility(view.GONE);
            }

            super.onReceivedError(view, request, error);

        }

        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        @Override
        public void onReceivedHttpError(WebView view,
                                        WebResourceRequest request, WebResourceResponse errorResponse) {
            if (isConnected()) {
                noInternetLayout.setVisibility(view.GONE);
                view.setVisibility(view.VISIBLE);
//                final Snackbar snackBar = Snackbar.make(view, "HttpError : " + errorResponse.getReasonPhrase(), Snackbar.LENGTH_INDEFINITE);
//
//                snackBar.setAction("Reload", new View.OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        webView.loadUrl("javascript:window.location.reload( true )");
//                    }
//                });
                //snackBar.show();
            } else {
//                final Snackbar snackBar = Snackbar.make(view, "Sin conexión a internet ", Snackbar.LENGTH_INDEFINITE);
//                snackBar.setAction("Conéctese a una red WiFi o active los datos", new View.OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        startActivityForResult(new Intent(Settings.ACTION_WIRELESS_SETTINGS), 0);
//                        webView.loadUrl("javascript:window.location.reload( true )");
//                        snackBar.dismiss();
//                    }
//                });
                //snackBar.show();

                noInternetLayout.setVisibility(view.VISIBLE);
                webView.setVisibility(view.GONE);

            }
            super.onReceivedHttpError(view, request, errorResponse);
        }

        @Override
        public void onPageFinished(WebView view, String url) {

            if (webViewPreviousState == PAGE_STARTED) {
                if (null != loadingDialog) {
                    spinner.setVisibility(view.GONE);
                    view.setVisibility(view.VISIBLE);
                    loadingDialog.dismiss();
                    loadingDialog = null;
                    if(!isConnected()) {
                        webView.setVisibility(webView.GONE);
                    }
                }
            }
        }
    }


    public boolean isConnected() {
        ConnectivityManager cm = (ConnectivityManager)
                this.getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo() != null;
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS: {
                Map<String, Integer> perms = new HashMap<String, Integer>();
                // Initial
                perms.put(Manifest.permission.ACCESS_FINE_LOCATION, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.CAMERA, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.READ_EXTERNAL_STORAGE, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.WRITE_EXTERNAL_STORAGE, PackageManager.PERMISSION_GRANTED);

                // Fill with results
                for (int i = 0; i < permissions.length; i++)
                    perms.put(permissions[i], grantResults[i]);

                // Check for ACCESS_FINE_LOCATION
                if (perms.get(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED


                ) {
                    // All Permissions Granted

                    // Permission Denied
                    //Toast.makeText(webView.getContext(), "Permisos otorgados.", Toast.LENGTH_SHORT)
                    //      .show();

                } else {
                    // Permission Denied
                    Toast.makeText(webView.getContext(), "Uno o más permisos han sido bloqueados por esta aplicación.", Toast.LENGTH_SHORT)
                            .show();

                    finish();
                }
                // Check for CAMERA
                if (perms.get(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED


                ) {
                    // All Permissions Granted

                    // Permission Denied
                    //Toast.makeText(webView.getContext(), "Permisos otorgados.", Toast.LENGTH_SHORT)
                    //      .show();

                } else {
                    // Permission Denied
                    Toast.makeText(webView.getContext(), "Uno o más permisos han sido bloqueados por esta aplicación.", Toast.LENGTH_SHORT)
                            .show();

                    finish();
                }
                if (perms.get(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED


                ) {
                    // All Permissions Granted

                    // Permission Denied
                    //Toast.makeText(webView.getContext(), "Permisos otorgados.", Toast.LENGTH_SHORT)
                    //      .show();

                } else {
                    // Permission Denied
                    Toast.makeText(webView.getContext(), "Uno o más permisos han sido bloqueados por esta aplicación.", Toast.LENGTH_SHORT)
                            .show();

                    finish();
                }
                if (perms.get(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED


                ) {
                    // All Permissions Granted

                    // Permission Denied
                    //Toast.makeText(webView.getContext(), "Permisos otorgados.", Toast.LENGTH_SHORT)
                    //      .show();

                } else {
                    // Permission Denied
                    Toast.makeText(webView.getContext(), "Uno o más permisos han sido bloqueados por esta aplicación.", Toast.LENGTH_SHORT)
                            .show();

                    finish();
                }
            }
            break;
            default:
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }
    @TargetApi(Build.VERSION_CODES.M)
    private void fuckMarshMallow() {
        List<String> permissionsNeeded = new ArrayList<String>();

        final List<String> permissionsList = new ArrayList<String>();
        if (!addPermission(permissionsList, Manifest.permission.ACCESS_FINE_LOCATION))
            permissionsNeeded.add("Show Location");
        if (!addPermission(permissionsList, Manifest.permission.CAMERA))
            permissionsNeeded.add("Camera");
        if (!addPermission(permissionsList, Manifest.permission.READ_EXTERNAL_STORAGE))
            permissionsNeeded.add("Leer");
        if (!addPermission(permissionsList, Manifest.permission.WRITE_EXTERNAL_STORAGE))
            permissionsNeeded.add("Escribir");
        if (permissionsList.size() > 0) {
            if (permissionsNeeded.size() > 0) {

                // Need Rationale
                String message = "Kombicar necesita permisos a " + permissionsNeeded.get(0);

                for (int i = 1; i < permissionsNeeded.size(); i++)
                    message = message + ", " + permissionsNeeded.get(i);

                /*showMessageOKCancel(message,
                        new DialogInterface.OnClickListener() {

                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                requestPermissions(permissionsList.toArray(new String[permissionsList.size()]),
                                        REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
                            }
                        }); */
                requestPermissions(permissionsList.toArray(new String[permissionsList.size()]),
                        REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
                return;
            }
            requestPermissions(permissionsList.toArray(new String[permissionsList.size()]),
                    REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
            return;
        }

//        Toast.makeText(webView.getContext(), "No se requieren nuevos permisos, Kombicar ejecutándose", Toast.LENGTH_SHORT)
//                .show();
    }
    private void showMessageOKCancel(String message, DialogInterface.OnClickListener okListener) {
        new AlertDialog.Builder(webView.getContext())
                .setMessage(message)
                .setPositiveButton("Ok", okListener)
                .setNegativeButton("Cancelar", null)
                .create()
                .show();
    }

    @TargetApi(Build.VERSION_CODES.M)
    private boolean addPermission(List<String> permissionsList, String permission) {

        if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            permissionsList.add(permission);
            // Check for Rationale Option
            if (!shouldShowRequestPermissionRationale(permission))
                return false;
        }
        return true;
    }
    @Override
    public boolean onKeyDown(int keyCode, @NonNull KeyEvent event){
        String webUrl = webView.getUrl();

        if(event.getAction() == KeyEvent.ACTION_DOWN){
            switch(keyCode){
                case KeyEvent.KEYCODE_BACK:
                    if(webView.canGoBack()){
                        if((webUrl.contains("url"))){
                            new AlertDialog.Builder(this).setTitle("Información")
                                    .setIcon(R.mipmap.ic_launcher_kombi)
                                    .setMessage("¿Quieres salir de Kombicar")
                                    .setPositiveButton("yes", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {

                                            Intent intent = new Intent(Intent.ACTION_MAIN);
                                            intent.addCategory(Intent.CATEGORY_HOME);
                                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                            startActivity(intent);
                                            finish();
                                        }
                                    }).setNegativeButton("no", null).show();
                        }
                        else
                        if((webUrl.contains("url"))){
                            Toast.makeText(this, "Press the X button.",
                                    Toast.LENGTH_SHORT).show();
                        }
                        else
                        if((webUrl.contains("url")||(webUrl.contains("file:///android_asset/error_page.html")||webUrl.contains("url")))) {
                            new AlertDialog.Builder(this).setTitle("Información")
                                    .setIcon(R.mipmap.ic_launcher_kombi)
                                    .setMessage("¿Quieres salir de Kombicar?")
                                    .setPositiveButton("yes", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {

                                            Intent intent = new Intent(Intent.ACTION_MAIN);
                                            intent.addCategory(Intent.CATEGORY_HOME);
                                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                            startActivity(intent);
                                            finish();
                                        }
                                    }).setNegativeButton("no", null).show();
                        }else {
                            webView.goBack();
                        }
                    }else {
                        new AlertDialog.Builder(this).setTitle("Información")
                                .setIcon(R.mipmap.ic_launcher_kombi)
                                .setMessage("¿Quieres salir de Kombicar?")
                                .setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {

                                        Intent intent = new Intent(Intent.ACTION_MAIN);
                                        intent.addCategory(Intent.CATEGORY_HOME);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                        finish();
                                    }
                                }).setNegativeButton("No", null).show();
                    }
                    return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }



    /**
     * Checks if the app has permission to write to device storage
     *
     * If the app does not has permission then the user will be prompted to grant permissions
     *
     * @param activity
     */

    public static void verifyStoragePermissions(Activity activity) {
        // Check if we have write permission
        int permission = ActivityCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE);

        if (permission != PackageManager.PERMISSION_GRANTED) {
            // We don't have permission so prompt the user
            ActivityCompat.requestPermissions(
                    activity,
                    PERMISSIONS_STORAGE,
                    REQUEST_EXTERNAL_STORAGE
            );
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

            if (requestCode != INPUT_FILE_REQUEST_CODE || mFilePathCallback == null) {
                super.onActivityResult(requestCode, resultCode, data);
                return;
            }

            Uri[] results = null;

            // Check that the response is a good one
            if (resultCode == Activity.RESULT_OK) {

                if (data == null) {
                    // If there is not data, then we may have taken a photo
                    if (mCameraPhotoPath != null) {
                        results = new Uri[]{Uri.parse(mCameraPhotoPath)};
                    }

                } else {
                    String dataString = data.getDataString();

                    if (dataString != null) {
                        results = new Uri[]{Uri.parse(dataString)};
                    }
                }

            }

            mFilePathCallback.onReceiveValue(results);
            mFilePathCallback = null;

        } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.KITKAT) {

            if (requestCode != FILECHOOSER_RESULTCODE || mUploadMessage == null) {
                super.onActivityResult(requestCode, resultCode, data);
                return;
            }

            if (requestCode == FILECHOOSER_RESULTCODE) {

                if (null == this.mUploadMessage) {
                    return;
                }

                Uri result = null;

                try {

                    if (resultCode != RESULT_OK) {
                        result = null;
                    } else {
                        // retrieve from the private variable if the intent is null
                        result = data == null ? mCapturedImageURI : data.getData();
                    }

                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "activity :" + e,
                            Toast.LENGTH_LONG).show();
                }

                mUploadMessage.onReceiveValue(result);
                mUploadMessage = null;
            }
        }
        return;
    }

    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES);
        try {
            File imageFile = File.createTempFile(
                    imageFileName,  /* prefix */
                    ".jpg",         /* suffix */
                    storageDir      /* directory */
            );

            return imageFile;
        }catch (IOException e){
            Toast.makeText(getApplicationContext(), "activity :" + e,
                    Toast.LENGTH_LONG).show();
            e.printStackTrace();

            return null;
        }


    }



}

