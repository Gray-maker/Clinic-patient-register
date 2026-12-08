package ke.ac.dkut.clinicregister;

import android.app.*;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.*;
import java.util.*;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {
    private EditText idInput, nameInput, ageInput, phoneInput;
    private RadioGroup genderGroup;
    private Spinner wardSpinner;
    private Switch admittedSwitch;
    private RecyclerView recycler;
    private PatientAdapter adapter;
    private FirebaseFirestore db;
    private ListenerRegistration registration;
    private final String[] wards = {"Outpatient", "Maternity", "Paediatrics", "Surgical"};

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        db = FirebaseFirestore.getInstance();
        buildScreen();
        adapter = new PatientAdapter(this::fillForm);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        registration = db.collection("patients").addSnapshotListener((snap, error) -> {
            if (error != null) { toast("Could not load patients: " + error.getMessage()); return; }
            if (snap == null) return;
            List<Patient> list = new ArrayList<>();
            for (DocumentSnapshot doc : snap.getDocuments()) {
                Patient p = doc.toObject(Patient.class);
                if (p != null) { p.setPatientId(doc.getId()); list.add(p); }
            }
            adapter.setPatients(list);
        });
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(28, 24, 28, 24);
        root.setBackgroundColor(0xFFF5F8F7);
        scroll.addView(root);
        TextView title = new TextView(this); title.setText("Afya Bora Health Centre\nClinic Patient Register");
        title.setTextSize(23); title.setTextColor(0xFF176B5B); title.setPadding(0,0,0,20); root.addView(title);
        idInput = field(root, "Patient ID (e.g. P0001)", InputType.TYPE_CLASS_TEXT);
        nameInput = field(root, "Full name", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        TextView genderLabel = label("Gender"); root.addView(genderLabel);
        genderGroup = new RadioGroup(this); genderGroup.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton female = new RadioButton(this); female.setText("Female"); female.setTextColor(0xFF000000); female.setId(View.generateViewId());
        RadioButton male = new RadioButton(this); male.setText("Male"); male.setTextColor(0xFF000000); male.setId(View.generateViewId());
        genderGroup.addView(female); genderGroup.addView(male); root.addView(genderGroup);
        ageInput = field(root, "Age (0–120)", InputType.TYPE_CLASS_NUMBER);
        phoneInput = field(root, "Phone (07/01 followed by 8 digits)", InputType.TYPE_CLASS_PHONE);
        root.addView(label("Ward"));
        wardSpinner = new Spinner(this);
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, wards) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView v = (TextView) super.getView(position, convertView, parent);
                v.setTextColor(0xFF000000);
                return v;
            }
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView v = (TextView) super.getDropDownView(position, convertView, parent);
                v.setTextColor(0xFF000000);
                v.setBackgroundColor(0xFFFFFFFF);
                return v;
            }
        };
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        wardSpinner.setAdapter(spinnerAdapter);
        root.addView(wardSpinner);
        admittedSwitch = new Switch(this); admittedSwitch.setText("Currently admitted"); admittedSwitch.setTextColor(0xFF000000); root.addView(admittedSwitch);
        LinearLayout buttons = new LinearLayout(this); buttons.setOrientation(LinearLayout.VERTICAL);
        addButton(buttons, "Register patient", v -> createPatient());
        addButton(buttons, "Search / Load by ID", v -> readPatient());
        addButton(buttons, "Update patient", v -> updatePatient());
        addButton(buttons, "Delete patient", v -> confirmDelete());
        addButton(buttons, "Clear form", v -> clearForm());
        root.addView(buttons);
        root.addView(label("Registered patients (live updates)"));
        recycler = new RecyclerView(this); recycler.setNestedScrollingEnabled(false);
        root.addView(recycler, new LinearLayout.LayoutParams(-1, 520));
        setContentView(scroll);
    }

    private EditText field(LinearLayout root, String hint, int type) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setInputType(type); e.setHint(hint);
        e.setTextColor(0xFF000000); e.setHintTextColor(0xFF888888);
        root.addView(e, new LinearLayout.LayoutParams(-1, -2)); return e;
    }
    private TextView label(String value) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(16);
        t.setTextColor(0xFF263B37); t.setPadding(0, 14, 0, 5); return t;
    }
    private void addButton(LinearLayout parent, String title, View.OnClickListener action) {
        Button b = new Button(this); b.setText(title); b.setOnClickListener(action); parent.addView(b);
    }
    private String text(EditText e) { return e.getText().toString().trim(); }

    private Patient validate() {
        String id = text(idInput), name = text(nameInput), ageText = text(ageInput), phone = text(phoneInput);
        if (!Pattern.matches("P[0-9]{4}", id)) { idInput.setError("Use P followed by exactly 4 digits"); return null; }
        if (name.length() < 3) { nameInput.setError("Name must have at least 3 characters"); return null; }
        int checked = genderGroup.getCheckedRadioButtonId();
        if (checked == -1) { toast("Select Female or Male"); return null; }
        String gender = ((RadioButton)findViewById(checked)).getText().toString();
        if (ageText.isEmpty()) { ageInput.setError("Enter age"); return null; }
        int age;
        try { age = Integer.parseInt(ageText); } catch (NumberFormatException ex) { ageInput.setError("Enter a whole number"); return null; }
        if (age < 0 || age > 120) { ageInput.setError("Age must be from 0 to 120"); return null; }
        if (!Pattern.matches("0[17][0-9]{8}", phone)) { phoneInput.setError("Enter 10 digits starting with 07 or 01"); return null; }
        return new Patient(id, name, gender, age, phone, wardSpinner.getSelectedItem().toString(), admittedSwitch.isChecked());
    }
    private void createPatient() {
        Patient p = validate(); if (p == null) return;
        DocumentReference ref = db.collection("patients").document(p.getPatientId());
        ref.set(p).addOnSuccessListener(v -> {
            toast("Patient registered successfully");
            clearForm();
        }).addOnFailureListener(e -> {
            toast("Registration failed: " + e.getMessage());
        });
    }
    private void readPatient() {
        String id = text(idInput);
        if (!Pattern.matches("P[0-9]{4}", id)) { idInput.setError("Enter an ID such as P0001"); return; }
        db.collection("patients").document(id).get().addOnSuccessListener(doc -> {
            if (!doc.exists()) { toast("Patient not found"); return; }
            Patient p = doc.toObject(Patient.class); if (p != null) { p.setPatientId(doc.getId()); fillForm(p); toast("Patient loaded"); }
        }).addOnFailureListener(e -> toast("Search failed: " + e.getMessage()));
    }
    private void updatePatient() {
        Patient p = validate(); if (p == null) return;
        Map<String,Object> changes = new HashMap<>();
        changes.put("fullName", p.getFullName()); changes.put("gender", p.getGender());
        changes.put("age", p.getAge()); changes.put("phone", p.getPhone());
        changes.put("ward", p.getWard()); changes.put("admitted", p.isAdmitted());
        db.collection("patients").document(p.getPatientId()).update(changes)
            .addOnSuccessListener(v -> toast("Patient updated"))
            .addOnFailureListener(e -> toast("Update failed (check patient ID): " + e.getMessage()));
    }
    private void confirmDelete() {
        String id = text(idInput);
        if (!Pattern.matches("P[0-9]{4}", id)) { idInput.setError("Enter a valid patient ID"); return; }
        new AlertDialog.Builder(this).setTitle("Delete patient?")
            .setMessage("Permanently delete record " + id + "?")
            .setNegativeButton("Cancel", (d,w) -> d.dismiss())
            .setPositiveButton("Delete", (d,w) -> db.collection("patients").document(id).delete()
                .addOnSuccessListener(v -> { toast("Patient deleted"); clearForm(); })
                .addOnFailureListener(e -> toast("Delete failed: " + e.getMessage()))).show();
    }
    private void fillForm(Patient p) {
        idInput.setText(p.getPatientId()); nameInput.setText(p.getFullName());
        ageInput.setText(String.valueOf(p.getAge())); phoneInput.setText(p.getPhone());
        for (int i=0;i<genderGroup.getChildCount();i++) {
            RadioButton rb=(RadioButton)genderGroup.getChildAt(i);
            if (rb.getText().toString().equals(p.getGender())) rb.setChecked(true);
        }
        int pos = Arrays.asList(wards).indexOf(p.getWard()); wardSpinner.setSelection(Math.max(pos,0));
        admittedSwitch.setChecked(p.isAdmitted());
    }
    private void clearForm() {
        idInput.setText(""); nameInput.setText(""); ageInput.setText(""); phoneInput.setText("");
        genderGroup.clearCheck(); wardSpinner.setSelection(0); admittedSwitch.setChecked(false);
    }
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }
    @Override protected void onDestroy() {
        super.onDestroy(); if (registration != null) registration.remove();
    }
}
