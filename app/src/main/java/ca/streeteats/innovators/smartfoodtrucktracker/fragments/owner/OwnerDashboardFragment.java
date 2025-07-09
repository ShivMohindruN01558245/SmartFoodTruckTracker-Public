/*
Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
Student ID: N01556548, N01558245, N01540737, N01558307
Section Number: Group 3
*/

package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class OwnerDashboardFragment extends Fragment {

    public OwnerDashboardFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_owner_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // You can initialize cards, charts, or text here
        // Example: TextView summaryText = view.findViewById(R.id.summary_text);
    }
}
