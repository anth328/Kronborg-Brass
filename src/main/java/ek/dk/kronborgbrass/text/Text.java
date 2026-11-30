package ek.dk.kronborgbrass.text;

import jakarta.persistence.*;

import java.util.concurrent.atomic.AtomicLong;

@Entity
public class Text {

    @Id
    @GeneratedValue
    private AtomicLong id;

    private String title;
    private String text;

    /// Her er til når vores image class er er klar!!!
    /// Ved dog ikke om vi skal lave flere Constructors eller bare have en hvor man har muligheden for null
    /*
    @Embeddable
    private classname image;
     */

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TextType type;

    // Default
    protected Text() {}

    // Con
    public Text(AtomicLong id, String title, String text, TextType type) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.type = type;
    }

    // Getters & Setters
    public AtomicLong getId() {
        return id;
    }

    public void setId(AtomicLong id) {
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

    public TextType getType() {
        return type;
    }

    public void setType(TextType type) {
        this.type = type;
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
