package com.example.museumlist;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.res.AssetManager;
import android.os.Bundle;
import android.os.StrictMode;   // per assignment handout
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainActivity extends AppCompatActivity {

    private TextView tv;
    private final ItemList the_list = ItemList.get();
    private static final double HIGH_PAY_THRESHOLD = 100000.00;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        Toolbar myToolbar = findViewById(R.id.my_toolbar);
        setSupportActionBar(myToolbar);

        // REQUIRED StrictMode lines
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        tv = findViewById(R.id.text_main);

        // Start EMPTY (no auto-loading)
        the_list.clear();
        tv.setText("List is empty. Use the app bar menu to load or add employees.");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    // Option 1: Display list (name, id, start year)
    public void onOption1(MenuItem i) {
        tv.setText("");
        if (the_list.isEmpty()) {
            tv.setText("List is empty.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Employee e : the_list.all()) {
            sb.append(e.getName()).append(", ")
              .append(e.getId()).append(", ")
              .append(e.getStartYear()).append('\n');
        }
        tv.setText(sb.toString());
    }

    // Option 2: Load list from web file
    public void onOption2(MenuItem i) {
        promptOneLine("Enter web file URL (7 lines per employee)", "https://", url -> {
            if (url.isEmpty()) {
                toast("No URL entered.");
                return;
            }
            try {
                List<String> lines = new ArrayList<>();
                URL u = new URL(url);
                Scanner sc = new Scanner(u.openStream());
                while (sc.hasNextLine()) {
                    lines.add(sc.nextLine().trim());
                }
                sc.close();

                if (lines.size() < 7) {
                    tv.setText("");
                    showError("Web file not found or not enough data.");
                    return;
                }

                the_list.clear();
                for (int k = 0; k + 6 < lines.size(); k += 7) {
                    Employee e = new Employee();
                    e.setName(lines.get(k));
                    e.setId(lines.get(k + 1));
                    e.setSalary(Double.parseDouble(lines.get(k + 2)));
                    e.setOffice(lines.get(k + 3));
                    e.setExtension(lines.get(k + 4));
                    e.setPerformanceRating(Double.parseDouble(lines.get(k + 5)));
                    e.setStartYear(Integer.parseInt(lines.get(k + 6)));
                    the_list.add(e);
                }

                tv.setText("Loaded " + the_list.size() + " employees from web file.\nUse \"Display list\" to view.");
            } catch (Exception ex) {
                tv.setText("");
                showError("Error loading from web: " + ex.getMessage());
            }
        });
    }

    // Option 3: Add one employee from assets
    public void onOption3(MenuItem i) {
        promptOneLine("Enter assets filename (e.g., new_employee.txt)", "new_employee.txt", fname -> {
            if (fname.isEmpty()) {
                toast("No file name entered.");
                return;
            }
            try {
                AssetManager am = getAssets();
                InputStream is = am.open(fname);
                BufferedReader br = new BufferedReader(new InputStreamReader(is));
                List<String> lines = new ArrayList<>();
                String line;
                while ((line = br.readLine()) != null) {
                    lines.add(line.trim());
                }
                br.close();

                if (lines.size() < 7) {
                    tv.setText("");
                    showError("Asset file must have 7 lines for exactly one employee.");
                    return;
                }

                Employee e = new Employee();
                e.setName(lines.get(0));
                e.setId(lines.get(1));
                e.setSalary(Double.parseDouble(lines.get(2)));
                e.setOffice(lines.get(3));
                e.setExtension(lines.get(4));
                e.setPerformanceRating(Double.parseDouble(lines.get(5)));
                e.setStartYear(Integer.parseInt(lines.get(6)));
                the_list.add(e);

                tv.setText("Added: " + e.getName() + " (" + e.getId() + ")");
            } catch (Exception ex) {
                tv.setText("");
                showError("Error reading assets: " + ex.getMessage());
            }
        });
    }

    // Option 4: Show employee details from ID
    public void onOption4(MenuItem i) {
        promptOneLine("Enter employee ID", "", id -> {
            if (id.isEmpty()) {
                toast("No ID entered.");
                return;
            }
            Employee e = the_list.findById(id);
            if (e == null) {
                showError("Employee not found: " + id);
                tv.setText("Employee not found: " + id);
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Name: ").append(e.getName()).append('\n');
            sb.append("Salary: $").append(new DecimalFormat("#,##0.00").format(e.getSalary())).append('\n');
            sb.append("Office: ").append(e.getOffice()).append('\n');
            sb.append("Extension: ").append(e.getExtension()).append('\n');
            sb.append("Performance rating: ").append(new DecimalFormat("0.0").format(e.getPerformanceRating())).append('\n');

            double bonus = e.getBonus();
            if (bonus > 0.0) {
                sb.append("Bonus: $").append(new DecimalFormat("#,##0.00").format(bonus)).append('\n');
            }
            int yrs = e.getYearsService();
            if (yrs == 0) {
                sb.append("Years of service: new employee\n");
            } else {
                sb.append("Years of service: ").append(yrs).append('\n');
            }
            tv.setText(sb.toString());
        });
    }

    // Option 5: Remove employee by ID
    public void onOption5(MenuItem i) {
        promptOneLine("Enter employee ID to remove", "", id -> {
            if (id.isEmpty()) {
                toast("No ID entered.");
                return;
            }
            boolean removed = the_list.removeById(id);
            if (removed) {
                tv.setText("Removed employee with ID: " + id);
            } else {
                showError("Employee not found: " + id);
                tv.setText("Employee not found: " + id);
            }
        });
    }

    // Option 6: Geometric average of salaries
    public void onOption6(MenuItem i) {
        if (the_list.isEmpty()) {
            tv.setText("No employees.");
            return;
        }
        double product = 1.0;
        int n = 0;
        for (Employee e : the_list.all()) {
            product *= e.getSalary();
            n++;
        }
        double geo = Math.pow(product, 1.0 / n);
        tv.setText("Geometric average of salaries: $" + new DecimalFormat("#,##0.00").format(geo));
    }

    // Option 7: Number of high-paid employees (>= 100,000)
    public void onOption7(MenuItem i) {
        int count = 0;
        for (Employee e : the_list.all()) {
            if (e.getSalary() >= HIGH_PAY_THRESHOLD) count++;
        }
        tv.setText("High-paid employees (≥ $100,000): " + count);
    }

    // Helpers
    private interface OneLineCallback { void onDone(String text); }

    private void promptOneLine(String title, String preset, OneLineCallback cb) {
        final EditText input = new EditText(this);
        input.setHint(title);
        input.setText(preset);
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(title)
                .setView(input)
                .setPositiveButton("OK", (d, w) -> cb.onDone(input.getText().toString().trim()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void showError(String message) {
        View root = findViewById(R.id.main);
        if (root != null) {
            Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
        } else {
            toast(message);
        }
    }
}
