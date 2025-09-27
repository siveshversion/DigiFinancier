package com.cognitionthirst.mask.digifinancier;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;



import java.util.ArrayList;
import java.util.Arrays;

public class Utilities extends AppCompatActivity {
    private ListView mainListView ;
    private ArrayAdapter<String> listAdapter ;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_utilities);
        // Find the ListView resource.
        mainListView = (ListView) findViewById( R.id.mainListView );




        // Create a List of utilities.
        String[] planets = new String[] {"", "Google Password Locker"};
        ArrayList<String> planetList = new ArrayList<String>();
        planetList.addAll( Arrays.asList(planets) );

        // Create ArrayAdapter using this list.
        listAdapter = new ArrayAdapter<String>(this, R.layout.simplerow, planetList);

        // Add more values. If you passed a String[] instead of a List<String>
        // into the ArrayAdapter constructor, you must not add more items.
        // Otherwise an exception will occur.
        listAdapter.add( "Google Sheet Viewer" );

        listAdapter.add( "Need For Software?" );


        // Set the ArrayAdapter as the ListView's adapter.
        mainListView.setAdapter( listAdapter );


        mainListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {
                switch( position )
                {
                    case 1:
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://passwords.google.com")));
                        break;

                    case 2:
                        Intent newActivity1 = new Intent(Utilities.this, Sheets.class);
                        startActivity(newActivity1);
                        break;

                    case 3:
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://cognitionthirst-technologies.business.site/")));
                        break;



                }
            }
        });

    }

}
