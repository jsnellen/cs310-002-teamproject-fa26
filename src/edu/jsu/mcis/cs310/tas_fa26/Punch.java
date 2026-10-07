/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

/**
 *
 * @author ayushacharya
 */
public class Punch {

    private Integer id;
    private Badge badge;
    private java.time.LocalDateTime originaltimestamp;
    private java.time.LocalDateTime adjustedtimestamp;
    private int terminalid;
    private EventType punchtype;
    private PunchAdjustmentType adjustmenttype;
    
    
    public Punch(int terminalid, Badge badge, EventType punchtype) {
        this.terminalid = terminalid;
        this.badge = badge;
        this.punchtype = punchtype;
        this.originaltimestamp = java.time.LocalDateTime.now();
        this.id = null;
        this.adjustedtimestamp = null;
        this.adjustmenttype = PunchAdjustmentType.NONE;
        
    }
    
    public Punch(int id, int terminalid, Badge badge,
            java.time.LocalDateTime originaltimestamp, EventType punchtype) {
        this.id = id;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = originaltimestamp;
        this.punchtype = punchtype;
        this.adjustedtimestamp = null;
        this.adjustmenttype = PunchAdjustmentType.NONE;
    }
    
    public Badge getBadge() {
        return badge;
    }

    public java.time.LocalDateTime getOriginaltimestamp() {
        return originaltimestamp;
    }

    public int getTerminalid() {
        return terminalid;
    }

    public EventType getPunchtype() {
        return punchtype;
    }
    
    public Integer getId() {
        return id;
    }

    public java.time.LocalDateTime getAdjustedtimestamp() {
        return adjustedtimestamp;
    } 

    public PunchAdjustmentType getAdjustmenttype() {
        return adjustmenttype;
    }
    

    public String printOriginal() {
        return String.format(
            "#%s %s: %s",
            badge.getId(),
            punchtype,
            originaltimestamp.format(
                java.time.format.DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss")
            ).toUpperCase()
        );
    }
    
    @Override
    public String toString() {
        return printOriginal();
    }

}

