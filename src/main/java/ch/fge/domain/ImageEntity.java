package ch.fge.domain;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "tb_image")
public class ImageEntity {

    @Id
    @GeneratedValue
    public UUID id;

    @Column(length = 200)
    public String fileName;

    @Column(length = 100)
    public String contentType;

    public byte[] content;

    public String getId() {
        return id.toString();
    }

    public String getFileName() {
        return fileName;
    }

    public ImageEntity setFileName(String fileName) {
        this.fileName = fileName;
        return this;
    }

    public String getContentType() {
        return contentType;
    }

    public ImageEntity setContentType(String contentType) {
        this.contentType = contentType;
        return this;
    }

    public byte[] getContent() {
        return content;
    }

    public ImageEntity setContent(byte[] content) {
        this.content = content;
        return this;
    }
}
