package com.cognitionthirst.mask.digifinancier;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.webkit.WebView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Setting extends AppCompatActivity {

    private FirebaseAuth.AuthStateListener authListener;
    private FirebaseAuth auth;
    private TextView email;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);





         String myurl="file:///android_asset/randomimage.html";
        WebView view=(WebView) this.findViewById(R.id.WebView);
        registerForContextMenu(view);
        view.setLongClickable(true);
        view.getSettings().setLoadWithOverviewMode(true);
        view.getSettings().setUseWideViewPort(true);
        view.getSettings().setJavaScriptEnabled(true);
        view.loadUrl(myurl);


        //get firebase auth instance
        auth = FirebaseAuth.getInstance();



//get current user
        final FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        email = (TextView) findViewById(R.id.email);

        if (user != null) {
            email.setText(user.getEmail());
        } else {
            email.setText("Not logged in");
        }


        TextView versioninfo = (TextView) findViewById(R.id.version_info);

        //Use the following code to get the version info from the Gradle build file.

       versioninfo.setText(versioninfo.getText() + String.format("\n DigiFinancier \n\n Version : %s ", "1.4"));





    }






    public  void ShowDialog(View view) {
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
        // Use modern Html.fromHtml overload
        alertDialogBuilder.setTitle(Html.fromHtml("<font color='#ff6861'>Log Me Out </font>", Html.FROM_HTML_MODE_LEGACY));



        alertDialogBuilder.setMessage(Html.fromHtml("<font color='#2D0C11'>\n Are You Sure? </font>", Html.FROM_HTML_MODE_LEGACY));

        alertDialogBuilder.setPositiveButton("Yes",  new DialogInterface.OnClickListener()
        {

            @Override

            public void onClick(DialogInterface dialog, int which)
            {

                Toast.makeText(Setting.this,"Logging out",Toast.LENGTH_SHORT).show();
                if (auth != null) {
                    auth.signOut();
                }
                startActivity(new Intent(Setting.this,LoginActivity.class));
                finish();

                // on success

            }



        });
        alertDialogBuilder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        alertDialogBuilder.create().show();






    }

}
