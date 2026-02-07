package com.unipay.controller;

import com.unipay.model.Class;
import com.unipay.model.AcademicYear;
import com.unipay.service.ClassService;
import com.unipay.service.AcademicYearService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Contrôleur pour la modification d'une classe
 */
public class EditClassDialogController {
    
    @FXML private TextField nameField;
    @FXML private TextField codeField;
    @FXML private ComboBox<String> levelCombo;
    @FXML private ComboBox<String> departmentCombo;
    @FXML private TextField feeField;
    @FXML private ComboBox<AcademicYear> academicYearCombo;
    @FXML private CheckBox activeCheckbox;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Label errorLabel;
    
    private ClassService classService;
    private AcademicYearService academicYearService;
    private Class currentClass;
    private boolean isNewClass = false;
    private Stage dialogStage;
    private Runnable onSaveCallback;

    @FXML
    public void initialize() {
        classService = new ClassService();
        academicYearService = new AcademicYearService();
        setupLevelCombo();
        setupDepartmentCombo();
        setupAcademicYearCombo();
    }

    private void setupLevelCombo() {
        levelCombo.getItems().addAll("L1", "L2", "L3", "M1", "M2");
    }

    private void setupDepartmentCombo() {
        departmentCombo.getItems().addAll(
            "Informatique",
            "Mathématiques",
            "Physique",
            "Chimie",
            "Biologie"
        );
    }

    private void setupAcademicYearCombo() {
        try {
            academicYearCombo.getItems().clear();
            academicYearCombo.getItems().addAll(academicYearService.getActiveAcademicYears());

            academicYearCombo.setCellFactory(listView -> new ListCell<>() {
                @Override
                protected void updateItem(AcademicYear item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getName());
                    }
                }
            });

            academicYearCombo.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(AcademicYear item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getName());
                    }
                }
            });
        } catch (Exception e) {
            // En cas d'erreur, on affiche un message dans le label d'erreur
            showError("Impossible de charger les années académiques: " + e.getMessage());
        }
    }

    /**
     * Initialise le dialogue pour une nouvelle classe
     */
    public void initNewClass() {
        isNewClass = true;
        currentClass = new Class();
        activeCheckbox.setSelected(true);
        levelCombo.setValue("L1");
    }

    /**
     * Initialise le dialogue pour modifier une classe existante
     */
    public void initEditClass(Class clazz) {
        isNewClass = false;
        currentClass = clazz;
        loadClassData();
    }

    private void loadClassData() {
        if (currentClass == null) return;
        
        nameField.setText(currentClass.getName());
        codeField.setText(currentClass.getCode());
        levelCombo.setValue(currentClass.getLevel());
        departmentCombo.setValue(currentClass.getDepartment());
        feeField.setText(String.valueOf(currentClass.getAnnualFee()));

        // Sélectionne l'année académique correspondant à l'ID de la classe
        if (academicYearCombo.getItems() != null) {
            for (AcademicYear year : academicYearCombo.getItems()) {
                if (year.getId() == currentClass.getAcademicYearId()) {
                    academicYearCombo.setValue(year);
                    break;
                }
            }
        }
        activeCheckbox.setSelected(currentClass.isActive());
    }

    @FXML
    private void handleSave() {
        // Validation
        String name = nameField.getText().trim();
        String code = codeField.getText().trim();
        String level = levelCombo.getValue();
        String department = departmentCombo.getValue();
        String feeText = feeField.getText().trim();
        AcademicYear academicYear = academicYearCombo.getValue();

        if (name.isEmpty()) {
            showError("Le nom de la classe est requis");
            return;
        }

        if (code.isEmpty()) {
            showError("Le code de la classe est requis");
            return;
        }

        if (level == null) {
            showError("Veuillez sélectionner un niveau");
            return;
        }

        if (department == null) {
            showError("Veuillez sélectionner un département");
            return;
        }

        double fee;
        try {
            fee = Double.parseDouble(feeText);
            if (fee < 0) {
                showError("Le montant des frais ne peut pas être négatif");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Montant des frais invalide");
            return;
        }

        if (academicYear == null || academicYear.getId() <= 0) {
            showError("Veuillez sélectionner une année académique");
            return;
        }

        // Mise à jour du modèle
        currentClass.setName(name);
        currentClass.setCode(code);
        currentClass.setLevel(level);
        currentClass.setDepartment(department);
        currentClass.setAnnualFee(fee);
        currentClass.setAcademicYearId(academicYear.getId());
        currentClass.setActive(activeCheckbox.isSelected());

        try {
            if (isNewClass) {
                classService.createClass(currentClass);
            } else {
                classService.updateClass(currentClass);
            }
            
            if (onSaveCallback != null) {
                onSaveCallback.run();
            }
            closeDialog();
        } catch (ClassService.ValidationException e) {
            showError("Erreur de validation: " + e.getMessage());
        } catch (Exception e) {
            showError("Erreur lors de la sauvegarde: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: red;");
    }

    private void closeDialog() {
        if (dialogStage != null) {
            dialogStage.close();
        }
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }

    public Class getCurrentClass() {
        return currentClass;
    }
}
