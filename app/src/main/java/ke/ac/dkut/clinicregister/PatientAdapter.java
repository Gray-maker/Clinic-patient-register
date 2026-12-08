package ke.ac.dkut.clinicregister;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientHolder> {
    public interface OnPatientClick { void onClick(Patient patient); }
    private final List<Patient> patients = new ArrayList<>();
    private final OnPatientClick listener;
    public PatientAdapter(OnPatientClick listener) { this.listener = listener; }
    public void setPatients(List<Patient> values) {
        patients.clear(); patients.addAll(values); notifyDataSetChanged();
    }
    @NonNull @Override public PatientHolder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        TextView view = new TextView(parent.getContext());
        view.setPadding(24, 22, 24, 22);
        view.setTextSize(15);
        view.setTextColor(0xFF000000);
        return new PatientHolder(view);
    }
    @Override public void onBindViewHolder(@NonNull PatientHolder holder, int position) {
        Patient p = patients.get(position);
        holder.text.setText(p.getPatientId() + "  •  " + p.getFullName() +
            "\n" + p.getWard() + " | " + p.getGender() + " | Age " + p.getAge() +
            "\n" + p.getPhone() + " | " + (p.isAdmitted() ? "Admitted" : "Not admitted"));
        holder.itemView.setOnClickListener(v -> listener.onClick(p));
    }
    @Override public int getItemCount() { return patients.size(); }
    static class PatientHolder extends RecyclerView.ViewHolder {
        TextView text;
        PatientHolder(@NonNull View item) { super(item); text = (TextView)item; }
    }
}
