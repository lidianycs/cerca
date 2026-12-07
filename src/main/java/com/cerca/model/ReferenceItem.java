package com.cerca.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.WritableIntegerValue;
import javafx.scene.paint.Color;

/**
 * Represents a reference entry displayed in the CERCA user interface.
 *
 * <p>PDF extraction and manual entry create these rows with metadata from the
 * source citation. Verification services fill in candidate database metadata
 * and a similarity score. The JavaFX properties let the table observe these
 * updates and let users review the result before exporting it.</p>
 *
 * @author Lidiany Cerqueira
 */
public class ReferenceItem {
	/** Row number assigned when the current reference list is loaded. */
	private final IntegerProperty id;
	/** Similarity score reported by a metadata service, expressed as a percentage. */
	private final IntegerProperty matchScore;
	/** Current label shown in the verification status column. */
	private final StringProperty status; 
	/** Color used to display the current status. */
	private final ObjectProperty<Color> statusColor;
	/** Authors parsed from the source citation. This can be {@code null} for manual entries. */
	private final StringProperty authors;
	/** Source citation's title, from PDF extraction or manual input. */
	private final StringProperty pdfTitle;
	/** Title returned by a metadata service during verification. Initially empty. */
	private final StringProperty dbTitle;
	/** Authors returned by the metadata service. Initially empty. */
	private final StringProperty dbAuthors; 
	/** DOI detected in the source citation, if present. */
	private final StringProperty doi;
	/** Original citation text, retained for display and title matching when needed. */
	private String rawText;
	/** Verification checkbox state. Both automated checks and manual review can set it. */
	private final BooleanProperty verified;

	/**
	 * Creates a reference row before any metadata lookup has run.
	 *
	 * @param id row number in the current reference list
	 * @param status initial status label, normally {@code WAITING}
	 * @param authors authors parsed from the source citation
	 * @param pdfTitle title parsed from the source citation
	 * @param rawText original citation text
	 * @param doi DOI detected in the citation, if available
	 */
	public ReferenceItem(int id, String status, String authors, String pdfTitle, String rawText, String doi) {
		this.id = new SimpleIntegerProperty(id);
		this.status = new SimpleStringProperty(status);
		this.statusColor = new SimpleObjectProperty<>(Color.GRAY);
		this.authors = new SimpleStringProperty(authors);
		this.pdfTitle = new SimpleStringProperty(pdfTitle);
		this.dbTitle = new SimpleStringProperty("");
		this.matchScore = new SimpleIntegerProperty(0);
		this.rawText = rawText;		
		this.dbAuthors = new SimpleStringProperty(""); 
		this.doi = new SimpleStringProperty(doi);
		this.verified = new SimpleBooleanProperty(false);
		
		this.verified.addListener((obs, oldVal, isChecked) -> {
            if (isChecked) {
                // If user checks the box, mark as Manually Verified
                this.status.set("✅ PASS");
                this.statusColor.set(Color.GREEN);
            } else {
                // If user UNCHECKS the box, revert status based on the score
                if (matchScore.get() >= 75) {
                	this.status.set("✅ PASS");
                    this.statusColor.set(Color.GREEN); 
                }else if (matchScore.get() > 50) {
                	this.status.set("! CHECK");
                    this.statusColor.set(Color.ORANGE);
                } else {
                	this.status.set("❌ FAIL");
                	this.statusColor.set(Color.RED);
                }
            }
        });
    
	}

	public IntegerProperty idProperty() {
		return id;
	}

	public StringProperty statusProperty() {
		return status;
	}

	public ObjectProperty<javafx.scene.paint.Color> statusColorProperty() {
		return statusColor;
	}

	public StringProperty authorsProperty() {
		return authors;
	}

	public StringProperty pdfTitleProperty() {
		return pdfTitle;
	}

	/**
	 * Exposes the title returned by the verification service for binding to the table.
	 *
	 * @return candidate database title property shared by Crossref and other providers
	 */
	public StringProperty crossrefTitleProperty() {
		return dbTitle;
	}

	public int getMatchScore() {
		return matchScore.get();
	}

	/**
	 * Stores candidate metadata and its similarity score for the current reference.
	 *
	 * @param title title returned by the provider
	 * @param authors authors returned by the provider
	 * @param score similarity score as a percentage
	 */
	public void setCrossrefData(String title, String authors, int score) {
		this.dbTitle.set(title);
		this.dbAuthors.set(authors);
		this.matchScore.set(score);
	}


	public String getPdfTitle() {
		return pdfTitle.get();
	}

	public String getRawText() {
		return rawText;
	}
	

	public StringProperty dBAuthorsProperty() {
		return dbAuthors;
	}

	public String getAuthors() {
		return authors.get();
	}

	public StringProperty doiProperty() {
		return doi;
	}

	public String getDetectedDoi() {
		return doi.get();
	}

	public String getDbTitle() {
		return dbTitle.get();
	}

	public String getDbAuthors() {
		return dbAuthors.get();
	}

	public int getId() {
		return id.get();
	}

	public IntegerProperty matchScoreProperty() {
		return matchScore;
	}

	public BooleanProperty verifiedProperty() {
		return verified;
	}

	public boolean isVerified() {
		return verified.get();
	}

	public void setVerified(boolean value) {
		this.verified.set(value);
	}
	
	
	public void markNotFound() {
		statusProperty().set("❌ NOT FOUND");
		statusColorProperty().set(Color.RED);
		matchScoreProperty().set(0);
		setVerified(true);		
	}

}
