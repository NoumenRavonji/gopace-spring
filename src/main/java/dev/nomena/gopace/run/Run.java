package dev.nomena.gopace.run;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "run")
public class Run {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant startedAt;
    @Column(name="distance_m")
    private BigDecimal distanceM;
    @Column(name="duration_s")
    private Integer durationS;
    @Column(name="elevation_gain_m")
    private Integer elevationGainM;
    private Short avgHr;
    @Enumerated(EnumType.STRING)
    private RunSource source;
    @Column( insertable = false, updatable = false)
    @Generated
    private Instant createdAt;

    @OneToMany( mappedBy = "run", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lap> laps = new ArrayList<>();

    protected Run(){

    }

    public Run(Instant startedAt, BigDecimal distanceM, Integer durationS, Integer elevationGainM, Short avgHr, RunSource source) {
        this.startedAt = startedAt;
        this.distanceM = distanceM;
        this.durationS = durationS;
        this.elevationGainM = elevationGainM;
        this.avgHr = avgHr;
        this.source = source;
    }

    public void addLap(Lap lap){
        laps.add(lap);
        lap.setRun(this);
    }

    public Long getId() {
        return id;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public BigDecimal getDistanceM() {
        return distanceM;
    }

    public void setDistanceM(BigDecimal distanceM) {
        this.distanceM = distanceM;
    }

    public Integer getDurationS() {
        return durationS;
    }

    public void setDurationS(Integer durationS) {
        this.durationS = durationS;
    }

    public Integer getElevationGainM() {
        return elevationGainM;
    }

    public void setElevationGainM(Integer elevationGainM) {
        this.elevationGainM = elevationGainM;
    }

    public Short getAvgHr() {
        return avgHr;
    }

    public void setAvgHr(Short avgHr) {
        this.avgHr = avgHr;
    }

    public RunSource getSource() {
        return source;
    }

    public void setSource(RunSource source) {
        this.source = source;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<Lap> getLaps() {
        return Collections.unmodifiableList(laps);
    }
}
