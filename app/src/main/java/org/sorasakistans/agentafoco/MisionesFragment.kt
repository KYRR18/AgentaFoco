package org.sorasakistans.agentafoco

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import kotlin.contracts.Returns

class MisionesFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_misiones, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val btnNewQuest = view.findViewById<View>(R.id.btn_new_quest)
        btnNewQuest?.setOnClickListener {
            onPushMissionCreateBtt()
        }
    }

    fun onPushMissionCreateBtt() {
        NuevaMisionDialogFragment().show(parentFragmentManager, "NuevaMisionDialog")
    }
}
