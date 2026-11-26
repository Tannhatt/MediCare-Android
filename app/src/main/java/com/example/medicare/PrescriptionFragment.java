package com.example.medicare;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class PrescriptionFragment extends Fragment {

    // Kho lưu trữ tạm trong phiên chạy để đồng bộ giữa Thêm đơn mới và Danh sách đơn
    public static final List<Prescription> SHARED_PRESCRIPTIONS = new ArrayList<>();

    private RecyclerView rvPrescriptionList;
    private View layoutEmpty;
    private ExtendedFloatingActionButton fabAddPrescription;
    private MedicationPrescriptionAdapter adapter;

    private final List<Prescription> filteredList = new ArrayList<>();
    private int selectedChipId = R.id.chipRxAll;
    private String searchKeyword = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_prescription, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackPrescription);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }

        rvPrescriptionList = view.findViewById(R.id.rvPrescriptionList);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        fabAddPrescription = view.findViewById(R.id.fabAddPrescription);

        if (SHARED_PRESCRIPTIONS.isEmpty()) {
            seedRichPrescriptions();
        }

        if (rvPrescriptionList != null) {
            rvPrescriptionList.setLayoutManager(new LinearLayoutManager(requireContext()));

            adapter = new MedicationPrescriptionAdapter(filteredList, new MedicationPrescriptionAdapter.OnPrescriptionClickListener() {
                @Override
                public void onItemClick(Prescription item) {
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, PrescriptionDetailFragment.newInstance(item))
                            .addToBackStack(null)
                            .commit();
                }

                @Override
                public void onDeleteClick(Prescription item, int position) {
                    SHARED_PRESCRIPTIONS.remove(item);
                    applyFilter();
                    Toast.makeText(getContext(), "Đã xóa đơn thuốc!", Toast.LENGTH_SHORT).show();
                }
            });

            rvPrescriptionList.setAdapter(adapter);
        }

        // Bấm nút "Thêm đơn mới" -> Mở giao diện AddPrescriptionFragment
        if (fabAddPrescription != null) {
            fabAddPrescription.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new AddPrescriptionFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        // Lọc theo Chip trạng thái
        ChipGroup chipGroupStatus = view.findViewById(R.id.chipGroupPrescriptionStatus);
        if (chipGroupStatus != null) {
            chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
                selectedChipId = checkedIds.isEmpty() ? R.id.chipRxAll : checkedIds.get(0);
                applyFilter();
            });
        }

        // Tìm kiếm theo tên bệnh, bác sĩ hoặc tên thuốc
        EditText edtSearch = view.findViewById(R.id.edtSearchPrescription);
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchKeyword = s != null ? s.toString().trim().toLowerCase() : "";
                    applyFilter();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        applyFilter();
    }

    private void seedRichPrescriptions() {
        // Mỗi dòng thuốc theo chuẩn: Tên thuốc & Hàm lượng | Liều dùng | Giờ uống | Hướng dẫn chi tiết
        Prescription p1 = new Prescription(
                "RX-2601",
                "Viêm Dạ Dày Trào Ngược Thực Quản (GERD)",
                "28/10/2026",
                "PGS. TS Nguyễn Quốc Bảo",
                "Nexium 40mg (Esomeprazole)|1 viên • Sáng|07:30|Uống trước ăn sáng 30 phút, nuốt nguyên viên không nhai\n" +
                        "Gaviscon Dual Action|1 gói • Trưa|12:30|Uống sau bữa ăn trưa 30 phút để trung hòa axit\n" +
                        "Motilium-M 10mg (Domperidone)|1 viên • Sáng, Tối|07:30|Uống trước bữa ăn 15 phút giúp giảm đầy hơi, chướng bụng\n" +
                        "Phosphalugel (Nhôm Phosphat)|1 gói • Tối|20:30|Uống trước khi đi ngủ 30 phút bảo vệ niêm mạc dạ dày",
                "• Tuyệt đối kiêng rượu bia, cà phê, nước có gas, đồ chua cay và thức ăn nhiều dầu mỡ.\n• Không nằm ngay sau khi ăn trong vòng 2 giờ; kê cao đầu giường khoảng 15cm khi ngủ.\n• Tái khám sau 14 ngày để đánh giá đáp ứng điều trị.",
                true,
                "Lưu ý: Không dùng chung Gaviscon cùng lúc với các thuốc khác (cách nhau ít nhất 2 giờ)."
        );
        p1.setHospital("Bệnh viện Đại học Y Dược TP.HCM");
        p1.setSpecialty("Nội Khoa & Tiêu Hóa");
        p1.setStatus("Đang điều trị");

        Prescription p2 = new Prescription(
                "RX-2602",
                "Tăng Huyết Áp Độ 1 & Rối Loạn Lipid Máu",
                "22/10/2026",
                "BS. CKII Lê Hoàng Nam",
                "Coversyl 5mg (Perindopril)|1 viên • Sáng|07:00|Uống vào buổi sáng trước ăn, duy trì đều đặn mỗi ngày\n" +
                        "Concor 2.5mg (Bisoprolol)|1 viên • Sáng|07:00|Kiểm soát nhịp tim và ổn định huyết áp ban ngày\n" +
                        "Crestor 10mg (Rosuvastatin)|1 viên • Tối|20:00|Uống sau bữa ăn tối giúp hạ mỡ máu LDL hiệu quả\n" +
                        "Aspirin 81mg (pH8)|1 viên • Trưa|12:00|Uống ngay sau bữa ăn trưa để phòng ngừa huyết khối",
                "• Ăn nhạt (giảm muối dưới 5g/ngày), tăng cường rau xanh, cá biển và ngũ cốc nguyên hạt.\n• Đo huyết áp tại nhà 2 lần/ngày (sáng sau ngủ dậy và chiều tối), ghi vào mục Hồ sơ sức khỏe.\n• Không tự ý ngưng thuốc huyết áp khi thấy chỉ số trở về bình thường.",
                true,
                "Cảnh báo: Tránh ăn bưởi chùm trong thời gian dùng nhóm Statin hạ mỡ máu."
        );
        p2.setHospital("Bệnh viện Chợ Rẫy");
        p2.setSpecialty("Tim Mạch");
        p2.setStatus("Đang điều trị");

        Prescription p3 = new Prescription(
                "RX-2603",
                "Viêm Mũi Họng Cấp & Viêm Phế Quản Nhẹ",
                "18/10/2026",
                "BS. CKII Phạm Hữu Đức",
                "Augmentin 625mg|1 viên • Sáng, Tối|08:00|Kháng sinh uống ngay đầu bữa ăn, dùng đủ 7 ngày không bỏ dở\n" +
                        "Alpha Choay|2 viên • Sáng, Trưa, Tối|08:00|Ngậm dưới lưỡi hoặc uống với nhiều nước để giảm phù nề họng\n" +
                        "Acemuc 200mg (Acetylcysteine)|1 gói • Sáng, Chiều|08:30|Hòa tan với nước lọc uống sau ăn giúp làm loãng đờm\n" +
                        "Telfast HD 180mg|1 viên • Tối|19:30|Giảm hắt hơi, sổ mũi, ngứa họng dị ứng",
                "• Súc họng bằng nước muối sinh lý Natri Clorid 0.9% ngày 3-4 lần.\n• Uống đủ 2 - 2.5 lít nước ấm mỗi ngày, tránh uống nước đá lạnh và nằm điều hòa dưới 25°C.\n• Đeo khẩu trang khi ra đường và giữ ấm vùng cổ ngực.",
                false,
                ""
        );
        p3.setHospital("Bệnh viện Nhi Đồng 2");
        p3.setSpecialty("Hô Hấp & Nhi Khoa");
        p3.setStatus("Đang điều trị");

        Prescription p4 = new Prescription(
                "RX-2604",
                "Viêm Da Cơ Địa Dị Ứng Theo Mùa",
                "05/10/2026",
                "BS. CKI Phạm Thanh Thảo",
                "Aerius 5mg (Desloratadine)|1 viên • Sáng|08:00|Kháng Histamin thế hệ mới không gây buồn ngủ, giảm ngứa nhanh\n" +
                        "Vitamin C 500mg + Kẽm|1 viên • Trưa|12:00|Uống sau ăn trưa tăng sức đề kháng và tái tạo biểu bì da\n" +
                        "Kem bôi Eumovate 0.05%|Bôi ngoài • Sáng, Tối|08:30|Thoa lớp mỏng lên vùng da viêm đỏ sau khi làm sạch da\n" +
                        "Dưỡng ẩm Cetaphil Cream|Bôi ngoài • 3 lần/ngày|13:00|Thoa duy trì toàn thân giúp phục hồi hàng rào bảo vệ da",
                "• Tắm nước ấm vừa phải (không tắm nước quá nóng), dùng sữa tắm dịu nhẹ không xà phòng.\n• Mặc quần áo vải cotton thoáng mát, tránh tiếp xúc trực tiếp hóa chất tẩy rửa.\n• Hoàn thành đợt điều trị 10 ngày.",
                false,
                ""
        );
        p4.setHospital("Phòng khám MediCare Trung Sơn");
        p4.setSpecialty("Da Liễu");
        p4.setStatus("Đã hoàn thành");

        SHARED_PRESCRIPTIONS.add(p1);
        SHARED_PRESCRIPTIONS.add(p2);
        SHARED_PRESCRIPTIONS.add(p3);
        SHARED_PRESCRIPTIONS.add(p4);
    }

    private void applyFilter() {
        filteredList.clear();

        for (Prescription p : SHARED_PRESCRIPTIONS) {
            String status = p.getStatus() != null ? p.getStatus() : "Đang điều trị";
            boolean matchStatus = true;
            if (selectedChipId == R.id.chipRxActive) {
                matchStatus = status.equalsIgnoreCase("Đang điều trị");
            } else if (selectedChipId == R.id.chipRxCompleted) {
                matchStatus = status.equalsIgnoreCase("Đã hoàn thành");
            }

            String title = p.getTitle() != null ? p.getTitle().toLowerCase() : "";
            String doctor = p.getDoctorName() != null ? p.getDoctorName().toLowerCase() : "";
            String meds = p.getMedsDetail() != null ? p.getMedsDetail().toLowerCase() : "";

            boolean matchKeyword = searchKeyword.isEmpty()
                    || title.contains(searchKeyword)
                    || doctor.contains(searchKeyword)
                    || meds.contains(searchKeyword);

            if (matchStatus && matchKeyword) {
                filteredList.add(p);
            }
        }

        if (adapter != null) {
            adapter.setPrescriptions(filteredList);
        }

        if (filteredList.isEmpty()) {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
            if (rvPrescriptionList != null) rvPrescriptionList.setVisibility(View.GONE);
        } else {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
            if (rvPrescriptionList != null) rvPrescriptionList.setVisibility(View.VISIBLE);
        }
    }
}