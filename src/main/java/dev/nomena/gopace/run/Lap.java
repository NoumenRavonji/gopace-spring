package dev.nomena.gopace.run;


import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "lap")
public class Lap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer lapIndex;
    @Column(name="distance_m")
    private BigDecimal distanceM;
    @Column(name="duration_s")
    private Integer durationS;
    private Short avgHr;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "run_id")
    private Run run;

    protected Lap(){

    }

    public Lap(Integer lapIndex, BigDecimal distanceM, Integer durationS, Short avgHr) {
        this.lapIndex = lapIndex;
        this.distanceM = distanceM;
        this.durationS = durationS;
        this.avgHr = avgHr;
    }

    public Long getId() {
        return id;
    }

    public Integer getLapIndex() {
        return lapIndex;
    }

    public void setLapIndex(Integer lapIndex) {
        this.lapIndex = lapIndex;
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

    public Short getAvgHr() {
        return avgHr;
    }

    public void setAvgHr(Short avgHr) {
        this.avgHr = avgHr;
    }

    public Run getRun() {
        return run;
    }

    public void setRun(Run run) {
        this.run = run;
    }
}
