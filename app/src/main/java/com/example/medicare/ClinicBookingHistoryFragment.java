package com.example.medicare;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ClinicBookingHistoryFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_clinic_booking_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackClinicHistory);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        View emptyLayout = view.findViewById(R.id.layoutEmptyClinicHistory);
        RecyclerView rv = view.findViewById(R.id.rvClinicBookingHistory);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<ClinicBookingStorage.BookingRecord> records = ClinicBookingStorage.getAllBookings(requireContext());
        if (records.isEmpty()) {
            emptyLayout.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        } else {
            emptyLayout.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
            rv.setAdapter(new HistoryAdapter(records));
        }
    }

    private class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {
        private final List<ClinicBookingStorage.BookingRecord> list;

        HistoryAdapter(List<ClinicBookingStorage.BookingRecord> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_clinic_booking_history, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            ClinicBookingStorage.BookingRecord r = list.get(position);
            h.tvCode.setText("MÃ PHIẾU: #" + r.bookingCode);
            h.tvClinic.setText(r.clinicName);
            h.tvDetails.setText("Chuyên khoa: " + r.specialty
                    + "\nBác sĩ khám: " + r.doctorName
                    + "\nNgười khám: " + r.patientName + " (" + r.patientPhone + ")"
                    + (r.patientAgeGender != null && !r.patientAgeGender.isEmpty() ? "\nThông tin: " + r.patientAgeGender : "")
                    + "\nThời gian hẹn: " + r.timeSlot + " ngày " + r.date
                    + (r.symptom != null && !r.symptom.isEmpty() ? "\nTriệu chứng: " + r.symptom : ""));

            boolean editable = r.canEdit();
            if (editable) {
                long mins = r.getRemainingMinutes();
                long hrs = mins / 60;
                long remMins = mins % 60;
                h.tvCountdown.setText("Còn " + hrs + "h " + remMins + "p để sửa");
                h.tvCountdown.setBackgroundColor(Color.parseColor("#FFF8E1"));
                h.tvCountdown.setTextColor(Color.parseColor("#F57F17"));
                h.btnEdit.setAlpha(1f);
            } else {
                h.tvCountdown.setText("Đã khóa chỉnh sửa (>3h)");
                h.tvCountdown.setBackgroundColor(Color.parseColor("#EEEEEE"));
                h.tvCountdown.setTextColor(Color.parseColor("#757575"));
                h.btnEdit.setAlpha(0.5f);
            }

            h.btnQr.setOnClickListener(v -> QrCodeHelper.showQrDialog(
                    requireContext(),
                    "Mã QR Check-in Phòng Khám",
                    r.clinicName + "\n" + r.specialty + " • " + r.timeSlot + " (" + r.date + ")",
                    "CLINIC-" + r.bookingCode,
                    "Xuất trình mã QR này tại quầy lễ tân cơ sở y tế"
            ));

            h.btnEdit.setOnClickListener(v -> {
                if (!r.canEdit()) {
                    Toast.makeText(getContext(), "Phiếu khám đã quá 3 giờ kể từ lúc đặt nên không thể chỉnh sửa!", Toast.LENGTH_LONG).show();
                    return;
                }
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, ClinicDetailBookingFragment.newInstanceForEdit(r))
                        .addToBackStack(null)
                        .commit();
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final TextView tvCode, tvCountdown, tvClinic, tvDetails;
            final MaterialButton btnQr, btnEdit;

            VH(@NonNull View v) {
                super(v);
                tvCode = v.findViewById(R.id.tvHistBookingCode);
                tvCountdown = v.findViewById(R.id.tvHistEditCountdown);
                tvClinic = v.findViewById(R.id.tvHistClinicName);
                tvDetails = v.findViewById(R.id.tvHistDetails);
                btnQr = v.findViewById(R.id.btnHistShowQr);
                btnEdit = v.findViewById(R.id.btnHistEditBooking);
            }
        }
    }
}