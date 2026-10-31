package edu.jsu.mcis.cs310.tas_fa26;


import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import edu.jsu.mcis.cs310.tas_fa26.dao.PunchDAO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.*;
import static org.junit.Assert.*;

public class PunchCreateTest {

    private DAOFactory daoFactory;

    @Before
    public void setup() {

        daoFactory = new DAOFactory("tas.jdbc");

    }

    @Test
    public void testCreatePunch1() {

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        PunchDAO punchDAO = daoFactory.getPunchDAO();
        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

        /* Create New Punch Object */
        
        Punch p1 = new Punch(103, badgeDAO.find("021890C0"), EventType.CLOCK_IN);

        /* Create Timestamp Objects */
        
        LocalDateTime ots, rts;

        /* Get Punch Properties */
        
        String badgeid = p1.getBadge().getId();
        ots = p1.getOriginaltimestamp();
        int terminalid = p1.getTerminalid();
        EventType punchtype = p1.getPunchtype();

        /* Insert Punch Into Database */
        
        int punchid = punchDAO.create(p1);

        /* Retrieve New Punch */
        
        Punch p2 = punchDAO.find(punchid);

        /* Compare Punches */
        
        assertEquals(badgeid, p2.getBadge().getId());

        rts = p2.getOriginaltimestamp();

        assertEquals(terminalid, p2.getTerminalid());
        assertEquals(punchtype, p2.getPunchtype());
        assertEquals(ots.format(dtf), rts.format(dtf));

    }
    
    
    @Test
    public void testCreatePunch2() {

    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
    PunchDAO punchDAO = daoFactory.getPunchDAO();
    BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

    /* Create New Punch Object */

    Punch p1 = new Punch(104, badgeDAO.find("2986FF85"), EventType.CLOCK_OUT);

    /* Insert Punch Into Database */

    int punchid = punchDAO.create(p1);

    /* Retrieve New Punch */

    assertTrue(punchid > 0);
    Punch p2 = punchDAO.find(punchid);

    /* Compare Punches */

    assertNotNull(p2);
    assertEquals(p1.getBadge().getId(), p2.getBadge().getId());
    assertEquals(p1.getTerminalid(), p2.getTerminalid());
    assertEquals(p1.getPunchtype(), p2.getPunchtype());
    
    assertEquals(p1.getOriginaltimestamp().format(dtf),
    p2.getOriginaltimestamp().format(dtf));

}

    @Test
    public void testCreatePunch3() {

    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
    PunchDAO punchDAO = daoFactory.getPunchDAO();
    BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

    /* Create New Punch Object */

    Punch p1 = new Punch(107, badgeDAO.find("2A5620A0"), EventType.TIME_OUT);

    /* Insert Punch Into Database */

    int punchid = punchDAO.create(p1);

    /* Retrieve New Punch */

    assertTrue(punchid > 0);
    Punch p2 = punchDAO.find(punchid);

    /* Compare Punches */

    assertNotNull(p2);
    assertEquals(p1.getBadge().getId(), p2.getBadge().getId());
    assertEquals(p1.getTerminalid(), p2.getTerminalid());
    assertEquals(p1.getPunchtype(), p2.getPunchtype());
    
    assertEquals(p1.getOriginaltimestamp().format(dtf),
    p2.getOriginaltimestamp().format(dtf));

}

    @Test
    public void testCreatePunch4() {

    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
    PunchDAO punchDAO = daoFactory.getPunchDAO();
    BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

    /* Create New Punch Object */

    Punch p1 = new Punch(105, badgeDAO.find("398B1563"), EventType.CLOCK_IN);

    /* Insert Punch Into Database */

    int punchid = punchDAO.create(p1);

    /* Retrieve New Punch */

    assertTrue(punchid > 0);
    Punch p2 = punchDAO.find(punchid);

    /* Compare Punches */

    assertNotNull(p2);
    assertEquals(p1.getBadge().getId(), p2.getBadge().getId());
    assertEquals(p1.getTerminalid(), p2.getTerminalid());
    assertEquals(p1.getPunchtype(), p2.getPunchtype());
    
    assertEquals(p1.getOriginaltimestamp().format(dtf),
    p2.getOriginaltimestamp().format(dtf));


    }

    @Test
    public void testCreatePunch5() {

    PunchDAO punchDAO = daoFactory.getPunchDAO();
    BadgeDAO badgeDAO = daoFactory.getBadgeDAO();

    /* Create Punch With Unauthorized Terminal */

    Punch p1 = new Punch(999, badgeDAO.find("2986FF85"), EventType.CLOCK_IN);

    /* Attempt to Insert Punch Into Database */

    int punchid = punchDAO.create(p1);

    /* Verify Punch Was Rejected */

    assertEquals(0, punchid);

    }

}
