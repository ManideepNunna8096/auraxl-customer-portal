package com.auraxl.portal.request;

import com.auraxl.portal.catalog.TestStandard;
import com.auraxl.portal.user.AppUser;
import com.auraxl.portal.user.Organization;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "test_request")
public class TestRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_no", nullable = false, unique = true, updatable = false, length = 20)
    private String requestNo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "org_id", nullable = false, updatable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    private AppUser createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "engineer_id")
    private AppUser engineer;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "eut_name", nullable = false, length = 150)
    private String eutName;

    @Column(name = "eut_description", nullable = false, length = 4000)
    private String eutDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.SUBMITTED;

    @Column(name = "target_report_date")
    private LocalDate targetReportDate;

    @Version
    private Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "request_voltage_class", joinColumns = @JoinColumn(name = "request_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "voltage_class", nullable = false, length = 10)
    private Set<VoltageClass> voltageClasses = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "request_interface", joinColumns = @JoinColumn(name = "request_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "interface_type", nullable = false, length = 20)
    private Set<InterfaceType> interfaces = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(name = "request_standard",
            joinColumns = @JoinColumn(name = "request_id"),
            inverseJoinColumns = @JoinColumn(name = "standard_id"))
    private Set<TestStandard> standards = new LinkedHashSet<>();

    protected TestRequest() {
        // required by JPA
    }

    public TestRequest(String requestNo, Organization organization, AppUser createdBy,
                       String title, String eutName, String eutDescription,
                       Set<VoltageClass> voltageClasses, Set<InterfaceType> interfaces,
                       Set<TestStandard> standards, Priority priority, LocalDate targetReportDate) {
        this.requestNo = requestNo;
        this.organization = organization;
        this.createdBy = createdBy;
        updateDetails(title, eutName, eutDescription, voltageClasses, interfaces,
                standards, priority, targetReportDate);
    }

    public void updateDetails(String title, String eutName, String eutDescription,
                              Set<VoltageClass> voltageClasses, Set<InterfaceType> interfaces,
                              Set<TestStandard> standards, Priority priority,
                              LocalDate targetReportDate) {
        this.title = title;
        this.eutName = eutName;
        this.eutDescription = eutDescription;
        this.priority = priority;
        this.targetReportDate = targetReportDate;
        this.voltageClasses.clear();
        this.voltageClasses.addAll(voltageClasses);
        this.interfaces.clear();
        this.interfaces.addAll(interfaces);
        this.standards.clear();
        this.standards.addAll(standards);
    }

    public void changeStatus(RequestStatus newStatus) {
        this.status = newStatus;
    }

    public void assignEngineer(AppUser engineer) {
        this.engineer = engineer;
    }

    public Long getId() { return id; }
    public String getRequestNo() { return requestNo; }
    public Organization getOrganization() { return organization; }
    public AppUser getCreatedBy() { return createdBy; }
    public AppUser getEngineer() { return engineer; }
    public String getTitle() { return title; }
    public String getEutName() { return eutName; }
    public String getEutDescription() { return eutDescription; }
    public Priority getPriority() { return priority; }
    public RequestStatus getStatus() { return status; }
    public LocalDate getTargetReportDate() { return targetReportDate; }
    public Long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Set<VoltageClass> getVoltageClasses() { return voltageClasses; }
    public Set<InterfaceType> getInterfaces() { return interfaces; }
    public Set<TestStandard> getStandards() { return standards; }
}