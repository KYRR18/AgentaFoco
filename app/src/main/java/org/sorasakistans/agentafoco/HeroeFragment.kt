package org.sorasakistans.agentafoco

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class HeroeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_heroe, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val btnChangeName = view.findViewById<View>(R.id.btn_edit_hero_name)
        btnChangeName?.setOnClickListener {
            onClickChangeNameBtt()
        }
    }

    fun onClickChangeNameBtt(){
        EditarNombreDialogFragment().show(parentFragmentManager, "Editar Nombre de tu Leyenda")
    }
}
