package ch.bbw.bugtracker;

import ch.clip.trackzilla.common.PersonDto;
import jakarta.persistence.*;

@Entity
@Table(name = "app")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "app_id")
    private Integer id;

    @Column(name = "app_name", nullable = false)
    private String name;

    @Column(length = 2000, nullable = false)
    private String description;
    @Column(name = "owner_id", nullable = false)
    private Integer owner_id;

    @Transient
    private PersonDto owner;

    public Application() {
    }

    public Application(String name, Integer owner_id,
                       String description) {
        this.name = name;
        this.owner_id = owner_id;
        this.description = description;
    }

    public Application(String name, String description, PersonDto owner) {
        this.name = name;
        this.owner_id = owner.id();
        this.description = description;
        this.owner = owner;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getOwnerId() {
        return owner_id;
    }

    public void setOwnerId(Integer owner) {
        this.owner_id = owner;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {

        this.description = description;
    }

    @Override
    public String toString() {
        return "Application{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", owner=" + owner_id +
                ", ownerName='" + getOwnerName() + '\'' +
                ", description='" + description + '\'' +
                '}';
    }

    // ownerName/ownerRole stay in the REST representation; the values now come from PersonDto.
    // A name sent by a client is kept unsplit as firstName, so fullName() returns it unchanged.
    public void setOwnerName(String name) {
        this.owner = new PersonDto(owner_id, name, null, getOwnerRole());
    }

    public String getOwnerName() {
        if (owner == null || (owner.firstName() == null && owner.lastName() == null)) {
            return null;
        }
        return owner.fullName();
    }

    public void setOwnerRole(String role) {
        this.owner = owner == null
                ? new PersonDto(owner_id, null, null, role)
                : new PersonDto(owner.id(), owner.firstName(), owner.lastName(), role);
    }

    public String getOwnerRole() {
        return owner == null ? null : owner.role();
    }
}
