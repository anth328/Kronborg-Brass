package ek.dk.kronborgbrass.text;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.*;

@Entity
@JsonPropertyOrder
public class Text {

    @Id
    @GeneratedValue
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String text;

    /// Her er til når vores image class er er klar!!!
    /// Ved dog ikke om vi skal lave flere Constructors eller bare have en hvor man har muligheden for null
    /*
    @Embeddable
    private classname image;
     */

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TextType textType;

    // Default
    protected Text() {}

    // Con
    public Text(Long id, String title, String text, TextType textType) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.textType = textType;
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public TextType getTextType() {
        return textType;
    }

    public void setTextType(TextType textType) {
        this.textType = textType;
    }

    // ToString
    @Override
    public String toString() {
        return "Text{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", text='" + text + '\'' +
                '}';
    }
}
