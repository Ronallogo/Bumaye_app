package tg.ron.oneil.emmanuel.ondo.allogo.ondo.bumaye_app

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.*

class RegisterClientFragment : Fragment() {

    companion object {
        private const val MIN_NAME_LENGTH = 3
        private const val MIN_MONTANT = 1500
        private const val DATE_PATTERN = "dd/MM/yyyy"
        private const val TOGO_PHONE_REGEX = "^(\\+228)?[79]\\d{7}$"
    }

    // Enum pour les types de vêtements
    private enum class ClothType(val displayName: String) {
        PANT("Pantalon"),
        SHIRT("Chemise"),
        SKIRT("Jupe")
    }

    // Views
    private lateinit var pantContainer: LinearLayout
    private lateinit var shirtContainer: LinearLayout
    private lateinit var skirtContainer: LinearLayout
    private lateinit var measuresContainer: FrameLayout

    private lateinit var inputName: TextInputEditText
    private lateinit var inputSurname: TextInputEditText
    private lateinit var inputPhone: TextInputEditText
    private lateinit var inputDateCommande: TextInputEditText
    private lateinit var inputDateLivraison: TextInputEditText
    private lateinit var inputMontantTotal: TextInputEditText
    private lateinit var inputMontantPaye: TextInputEditText
    private lateinit var btnRegister: MaterialButton

    // Variables pour le mode édition
    private var isEditMode = false
    private var clientUuid: String? = null
    private var clientPosition: Int = -1
    private var selectedClothType: ClothType? = null
    private val dateFormat = SimpleDateFormat(DATE_PATTERN, Locale.FRANCE)
    private val measuresViewsCache = mutableMapOf<String, TextInputEditText?>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_register_client, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Vérifier si on est en mode édition
        checkEditMode()

        initializeViews(view)
        setupClicks()
        setupValidationListeners()

        // Si mode édition, pré-remplir les champs
        if (isEditMode) {
            populateFormForEdit()
        }
    }

    private fun checkEditMode() {
        arguments?.let { bundle ->
            isEditMode = bundle.getString("uuid") != null
            if (isEditMode) {
                clientUuid = bundle.getString("uuid")
                clientPosition = bundle.getInt("position", -1)
            }
        }
    }

    private fun initializeViews(view: View) {
        with(view) {
            pantContainer = findViewById(R.id.pant_container)
            shirtContainer = findViewById(R.id.shirt_container)
            skirtContainer = findViewById(R.id.skirt_container)
            measuresContainer = findViewById(R.id.mesure_container)

            inputName = findViewById(R.id.register_input_name)
            inputSurname = findViewById(R.id.login_input_username)
            inputPhone = findViewById(R.id.register_input_phone)
            inputDateCommande = findViewById(R.id.register_input_date_commande)
            inputDateLivraison = findViewById(R.id.register_input_date_livraison)
            inputMontantPaye = findViewById(R.id.montant_paye)
            inputMontantTotal = findViewById(R.id.montant_total)
            btnRegister = findViewById(R.id.btn_choice)
        }

        // Changer le texte du bouton si mode édition
        if (isEditMode) {
            btnRegister.text = "Mettre à jour"
        }

        measuresContainer.isVisible = false
    }

    private fun populateFormForEdit() {
        arguments?.let { bundle ->
            // Remplir les informations de base
            inputName.setText(bundle.getString("nom", ""))
            inputSurname.setText(bundle.getString("prenom", ""))
            inputPhone.setText(bundle.getString("phone", ""))
            inputDateCommande.setText(bundle.getString("dataCommande", ""))
            inputDateLivraison.setText(bundle.getString("dateLivraison", ""))
            inputMontantTotal.setText(bundle.getInt("montantTotal").toString())
            inputMontantPaye.setText(bundle.getInt("montantPaye").toString())

            // Déterminer et sélectionner le type de vêtement
            val vetement = bundle.getString("vetement", "")
            val clothType = when (vetement.toLowerCase()) {
                "pantalon" -> ClothType.PANT
                "chemise" -> ClothType.SHIRT
                "jupe" -> ClothType.SKIRT
                else -> null
            }

            clothType?.let { type ->
                selectClothType(type, getContainerForType(type))

                // Attendre un peu pour que les vues des mesures soient créées
                view?.postDelayed({
                    populateMeasuresForEdit(bundle, type)
                }, 100)
            }
        }
    }

    private fun getContainerForType(type: ClothType): LinearLayout {
        return when (type) {
            ClothType.PANT -> pantContainer
            ClothType.SHIRT -> shirtContainer
            ClothType.SKIRT -> skirtContainer
        }
    }

    private fun populateMeasuresForEdit(bundle: Bundle, type: ClothType) {
        when (type) {
            ClothType.PANT -> {
                findMeasureView(R.id.pant_ceinture)?.setText(bundle.getInt("ceinture").toString())
                findMeasureView(R.id.pant_longueur)?.setText(bundle.getInt("longueur").toString())
                findMeasureView(R.id.pant_cuisse)?.setText(bundle.getInt("cuisse").toString())
                findMeasureView(R.id.pant_bas)?.setText(bundle.getInt("bas").toString())
            }
            ClothType.SHIRT -> {
                findMeasureView(R.id.shirt_epaule)?.setText(bundle.getInt("epaule").toString())
                findMeasureView(R.id.shirt_poitrine)?.setText(bundle.getInt("poitrine").toString())
                findMeasureView(R.id.shirt_longueur)?.setText(bundle.getInt("longueur").toString())
                findMeasureView(R.id.shirt_manche)?.setText(bundle.getInt("manche").toString())
            }
            ClothType.SKIRT -> {
                findMeasureView(R.id.skirt_ceinture)?.setText(bundle.getInt("ceinture").toString())
                findMeasureView(R.id.skirt_hanche)?.setText(bundle.getInt("hanche").toString())
                findMeasureView(R.id.skirt_longueur)?.setText(bundle.getInt("longueur").toString())
                findMeasureView(R.id.skirt_bas)?.setText(bundle.getInt("bas").toString())
            }
        }
    }

    private fun setupClicks() {
        pantContainer.setOnClickListener {
            selectClothType(ClothType.PANT, pantContainer)
        }
        shirtContainer.setOnClickListener {
            selectClothType(ClothType.SHIRT, shirtContainer)
        }
        skirtContainer.setOnClickListener {
            selectClothType(ClothType.SKIRT, skirtContainer)
        }

        inputDateCommande.setOnClickListener { showDatePicker(inputDateCommande) }
        inputDateLivraison.setOnClickListener { showDatePicker(inputDateLivraison) }

        btnRegister.setOnClickListener {
            lifecycleScope.launch {
                if (isEditMode) {
                    validateAndUpdate()
                } else {
                    validateAndSave()
                }
            }
        }
    }

    // Le reste de votre code setupValidationListeners(), selectClothType(),
    // showDatePicker(), showMeasuresForType() reste inchangé...

    private fun showDatePicker(targetInput: TextInputEditText) {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Sélectionner une date")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        picker.addOnPositiveButtonClickListener { selectedDate ->
            activity?.runOnUiThread {
                targetInput.setText(dateFormat.format(Date(selectedDate)))
                if (inputDateCommande.text?.isNotEmpty() == true
                    && inputDateLivraison.text?.isNotEmpty() == true) {
                    validateDates()
                }
            }
        }

        parentFragmentManager.let {
            if (!it.isStateSaved) {
                picker.show(it, "DATE_PICKER")
            }
        }
    }

    private fun selectClothType(type: ClothType, selectedContainer: LinearLayout) {
        // Réinitialiser la sélection visuelle
        listOf(pantContainer, shirtContainer, skirtContainer).forEach { container ->
            container.setBackgroundResource(R.drawable.cloth_icon_background)
        }

        // Appliquer la nouvelle sélection
        selectedContainer.setBackgroundResource(R.drawable.cloth_icon_background)
        selectedClothType = type

        // Afficher les mesures correspondantes
        showMeasuresForType(type)
    }

    private fun showMeasuresForType(type: ClothType) {
        measuresContainer.isVisible = true
        measuresContainer.removeAllViews()
        measuresViewsCache.clear()

        val layoutId = when (type) {
            ClothType.PANT -> R.layout.fragment_pants_measure
            ClothType.SHIRT -> R.layout.fragment_shirt_measures
            ClothType.SKIRT -> R.layout.fragment_skirt_measures
        }

        val measureView = layoutInflater.inflate(layoutId, measuresContainer, false)
        measuresContainer.addView(measureView)
    }

    private suspend fun validateAndSave() {
        val validationResult = validateFormStepByStep()

        if (validationResult.isSuccess) {
            val formData = validationResult.getOrThrow()
            saveClientData(formData)
        } else {
            showToast(validationResult.exceptionOrNull()?.message ?: "Erreur de validation")
        }
    }

    private fun validateAndUpdate() {
        val validationResult = validateFormStepByStep()

        if (validationResult.isSuccess) {
            val formData = validationResult.getOrThrow()
            updateClientData(formData)
        } else {
            showToast(validationResult.exceptionOrNull()?.message ?: "Erreur de validation")
        }
    }

    private fun validateFormStepByStep(): Result<FormData> = runCatching {
        // 1. Validation des noms
        val name = validateName(inputName.text.toString().trim())
        val surname = validateName(inputSurname.text.toString().trim(), isSurname = true)

        // 2. Validation téléphone (optionnel)
        val phone = inputPhone.text.toString().trim()
        if (phone.isNotEmpty() && !isValidTogoPhone(phone)) {
            throw ValidationException("Numéro de téléphone invalide")
        }

        // 3. Validation des dates
        val dateCommande = validateDate(inputDateCommande.text.toString().trim(), "commande")
        val dateLivraison = validateDate(inputDateLivraison.text.toString().trim(), "livraison")

        // 4. Validation de l'ordre des dates
        validateDateOrder(dateCommande, dateLivraison)

        // 5. Validation type de vêtement
        val clothType = selectedClothType ?: throw ValidationException("Sélectionnez un type de vêtement")

        // 6. Validation montants
        val montantTotal = validateMontant(inputMontantTotal.text.toString().trim())
        val montantPaye = validateMontant(inputMontantPaye.text.toString().trim(), isPaye = true)

        if (montantPaye > montantTotal) {
            throw ValidationException("Le montant payé ne peut pas dépasser le montant total")
        }

        // 7. Validation mesures
        val measures = getMeasures()

        // Retourner toutes les données validées
        FormData(
            name = name,
            surname = surname,
            phone = phone,
            dateCommande = dateCommande,
            dateLivraison = dateLivraison,
            clothType = clothType,
            montantTotal = montantTotal,
            montantPaye = montantPaye,
            measures = measures
        )
    }

    // Classes d'aide
    private data class FormData(
        val name: String,
        val surname: String,
        val phone: String,
        val dateCommande: String,
        val dateLivraison: String,
        val clothType: ClothType,
        val montantTotal: Int,
        val montantPaye: Int,
        val measures: Map<String, String>
    )

    private class ValidationException(message: String) : Exception(message)

    // Les fonctions de validation restent les mêmes...
    private fun validateName(name: String, isSurname: Boolean = false): String {
        return when {
            name.isEmpty() -> {
                throw ValidationException(
                    if (isSurname) "Le prénom est obligatoire" else "Le nom est obligatoire"
                )
            }
            name.length < MIN_NAME_LENGTH -> throw ValidationException(
                if (isSurname) "Prénom trop court (min $MIN_NAME_LENGTH caractères)"
                else "Nom trop court (min $MIN_NAME_LENGTH caractères)"
            )
            else -> name
        }
    }

    private fun validateDate(dateString: String, type: String): String {
        if (dateString.isEmpty()) {
            throw ValidationException("Date de $type obligatoire")
        }

        return try {
            dateFormat.parse(dateString)
            dateString
        } catch (e: Exception) {
            throw ValidationException("Format de date invalide (JJ/MM/AAAA)")
        }
    }

    private fun validateDateOrder(dateCommande: String, dateLivraison: String) {
        try {
            val formatter = DateTimeFormatter.ofPattern(DATE_PATTERN)
            val debut = LocalDate.parse(dateCommande, formatter)
            val fin = LocalDate.parse(dateLivraison, formatter)

            if (!debut.isBefore(fin)) {
                throw ValidationException("La date de livraison doit être après la date de commande")
            }
        } catch (e: DateTimeParseException) {
            throw ValidationException("Format de date invalide")
        }
    }

    private fun validateMontant(montantString: String, isPaye: Boolean = false): Int {
        if (montantString.isEmpty()) {
            throw ValidationException(
                if (isPaye) "Montant payé obligatoire" else "Montant total obligatoire"
            )
        }

        return try {
            val montant = montantString.toInt()
            if (montant < MIN_MONTANT) {
                throw ValidationException("Le montant doit être supérieur à $MIN_MONTANT")
            }
            montant
        } catch (e: NumberFormatException) {
            throw ValidationException("Montant invalide")
        }
    }

    private fun setupValidationListeners() {
        inputMontantTotal.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) validateMontant()
        }

        inputMontantPaye.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) validateMontant()
        }

        inputDateLivraison.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus && inputDateCommande.text?.isNotEmpty() == true
                && inputDateLivraison.text?.isNotEmpty() == true) {
                validateDates()
            }
        }
    }

    private fun validateMontant() {
        try {
            val montantTotal = inputMontantTotal.text.toString().trim().toIntOrNull() ?: 0
            val montantPaye = inputMontantPaye.text.toString().trim().toIntOrNull() ?: 0

            when {
                montantTotal < MIN_MONTANT -> {
                    inputMontantTotal.error = "Minimum $MIN_MONTANT"
                }
                montantPaye > montantTotal -> {
                    inputMontantPaye.error = "Ne peut pas dépasser le total"
                }
                else -> {
                    inputMontantTotal.error = null
                    inputMontantPaye.error = null
                }
            }
        } catch (e: Exception) {
            // Ignorer les erreurs
        }
    }

    private fun validateDates() {
        try {
            val dateCommande = inputDateCommande.text.toString().trim()
            val dateLivraison = inputDateLivraison.text.toString().trim()

            if (dateCommande.isNotEmpty() && dateLivraison.isNotEmpty()) {
                val formatter = DateTimeFormatter.ofPattern(DATE_PATTERN)
                val debut = LocalDate.parse(dateCommande, formatter)
                val fin = LocalDate.parse(dateLivraison, formatter)

                if (!debut.isBefore(fin)) {
                    inputDateLivraison.error = "Doit être après la commande"
                } else {
                    inputDateLivraison.error = null
                }
            }
        } catch (e: Exception) {
            // Ignorer les erreurs
        }
    }

    private fun getMeasures(): Map<String, String> {
        val clothType = selectedClothType ?: return emptyMap()

        return when (clothType) {
            ClothType.PANT -> getPantMeasures()
            ClothType.SHIRT -> getShirtMeasures()
            ClothType.SKIRT -> getSkirtMeasures()
        }
    }

    private fun getPantMeasures(): Map<String, String> {
        val measures = mutableMapOf<String, String>()

        measures["ceinture"] = findMeasureView(R.id.pant_ceinture)?.text?.toString()?.trim() ?: ""
        measures["longueur"] = findMeasureView(R.id.pant_longueur)?.text?.toString()?.trim() ?: ""
        measures["cuisse"] = findMeasureView(R.id.pant_cuisse)?.text?.toString()?.trim() ?: ""
        measures["bas"] = findMeasureView(R.id.pant_bas)?.text?.toString()?.trim() ?: ""

        return measures
    }

    private fun getShirtMeasures(): Map<String, String> {
        val measures = mutableMapOf<String, String>()

        measures["epaule"] = findMeasureView(R.id.shirt_epaule)?.text?.toString()?.trim() ?: ""
        measures["poitrine"] = findMeasureView(R.id.shirt_poitrine)?.text?.toString()?.trim() ?: ""
        measures["longueur"] = findMeasureView(R.id.shirt_longueur)?.text?.toString()?.trim() ?: ""
        measures["manche"] = findMeasureView(R.id.shirt_manche)?.text?.toString()?.trim() ?: ""

        return measures
    }

    private fun getSkirtMeasures(): Map<String, String> {
        val measures = mutableMapOf<String, String>()

        measures["ceinture"] = findMeasureView(R.id.skirt_ceinture)?.text?.toString()?.trim() ?: ""
        measures["hanche"] = findMeasureView(R.id.skirt_hanche)?.text?.toString()?.trim() ?: ""
        measures["longueur"] = findMeasureView(R.id.skirt_longueur)?.text?.toString()?.trim() ?: ""
        measures["bas"] = findMeasureView(R.id.skirt_bas)?.text?.toString()?.trim() ?: ""

        return measures
    }

    private fun findMeasureView(viewId: Int): TextInputEditText? {
        return measuresViewsCache.getOrPut(viewId.toString()) {
            measuresContainer.findViewById(viewId)
        }
    }

    private fun saveClientData(formData: FormData) {
        val client = DataClient(
            uuid = UUID.randomUUID().toString(),
            nom = formData.name,
            prenom = formData.surname,
            dateLivraison = formData.dateLivraison,
            prixCommande = formData.montantTotal,
            dataCommande = formData.dateCommande,
            phone = formData.phone,
            montantPaye = formData.montantPaye,
            montantReste = formData.montantTotal - formData.montantPaye,
            montantTotal = formData.montantTotal,
            vetement = formData.clothType.displayName,
            epaule = formData.measures["epaule"]?.toIntOrNull() ?: 0,
            hanche = formData.measures["hanche"]?.toIntOrNull() ?: 0,
            manche = formData.measures["manche"]?.toIntOrNull() ?: 0,
            cuisse = formData.measures["cuisse"]?.toIntOrNull() ?: 0,
            taille = formData.measures["taille"]?.toIntOrNull() ?: 0, // Note: taille n'est pas dans les mesures
            bas = formData.measures["bas"]?.toIntOrNull() ?: 0,
            poitrine = formData.measures["poitrine"]?.toIntOrNull() ?: 0,
            longueur = formData.measures["longueur"]?.toIntOrNull() ?: 0,
            ceinture = formData.measures["ceinture"]?.toIntOrNull() ?: 0
        )

        ClientService.addClient(client)
        showToast("Client enregistré avec succès!")
        clearForm()
        navigateBackToList()
    }

    private fun updateClientData(formData: FormData) {
        val client = DataClient(
            uuid = clientUuid ?: UUID.randomUUID().toString(),
            nom = formData.name,
            prenom = formData.surname,
            dateLivraison = formData.dateLivraison,
            prixCommande = formData.montantTotal,
            dataCommande = formData.dateCommande,
            phone = formData.phone,
            montantPaye = formData.montantPaye,
            montantReste = formData.montantTotal - formData.montantPaye,
            montantTotal = formData.montantTotal,
            vetement = formData.clothType.displayName,
            epaule = formData.measures["epaule"]?.toIntOrNull() ?: 0,
            hanche = formData.measures["hanche"]?.toIntOrNull() ?: 0,
            manche = formData.measures["manche"]?.toIntOrNull() ?: 0,
            cuisse = formData.measures["cuisse"]?.toIntOrNull() ?: 0,
            taille = formData.measures["taille"]?.toIntOrNull() ?: 0,
            bas = formData.measures["bas"]?.toIntOrNull() ?: 0,
            poitrine = formData.measures["poitrine"]?.toIntOrNull() ?: 0,
            longueur = formData.measures["longueur"]?.toIntOrNull() ?: 0,
            ceinture = formData.measures["ceinture"]?.toIntOrNull() ?: 0
        )

        val success = ClientService.updateClient(client)

        if (success) {
            showToast("Client mis à jour avec succès!")
            navigateBackToList()
        } else {
            showToast("Erreur lors de la mise à jour du client")
        }
    }

    private fun navigateBackToList() {
        // Retourner à la liste des clients
        parentFragmentManager.popBackStack()
    }

    private fun clearForm() {
        if (!isEditMode) {
            listOf(
                inputName, inputSurname, inputPhone,
                inputDateCommande, inputDateLivraison,
                inputMontantTotal, inputMontantPaye
            ).forEach { it.text?.clear() }

            selectedClothType = null
            listOf(pantContainer, shirtContainer, skirtContainer).forEach { container ->
                container.setBackgroundResource(R.drawable.cloth_icon_background)
            }

            measuresContainer.isVisible = false
            measuresContainer.removeAllViews()
            measuresViewsCache.clear()
        }
    }

    private fun showToast(message: String) {
        activity?.runOnUiThread {
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun isValidTogoPhone(phone: String): Boolean {
        return TOGO_PHONE_REGEX.toRegex().matches(phone.trim())
    }

    override fun onDestroyView() {
        measuresViewsCache.clear()
        super.onDestroyView()
    }
}