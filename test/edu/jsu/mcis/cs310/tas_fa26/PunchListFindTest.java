package edu.jsu.mcis.cs310.tas_fa26;

import edu.jsu.mcis.cs310.tas_fa26.dao.BadgeDAO;
import edu.jsu.mcis.cs310.tas_fa26.dao.DAOFactory;
import java.time.*;
import java.util.ArrayList;
import org.junit.*;
import static org.junit.Assert.*;
import edu.jsu.mcis.cs310.tas_fa26.dao.*;
import java.time.LocalDate;

public class PunchListFindTest {

    private DAOFactory daoFactory;

    @Before
    public void setup() {

        daoFactory = new DAOFactory("tas.jdbc");

    }

    @Test
    public void testFindPunchList1() {

        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();

        /* Create StringBuilders for Test Output */
        
        StringBuilder s1 = new StringBuilder();
        StringBuilder s2 = new StringBuilder();

        /* Create Timestamp and Badge Objects for Punch List */
        
        LocalDate ts = LocalDate.of(2018, Month.SEPTEMBER, 17);

        Badge b = badgeDAO.find("67637925");

        /* Retrieve Punch List #1 (created by DAO) */
        
        ArrayList<Punch> p1 = punchDAO.list(b, ts);

        /* Export Punch List #1 Contents to StringBuilder */
        
        for (Punch p : p1) {
            s1.append(p.printOriginal());
            s1.append("\n");
        }

        /* Create Punch List #2 (created manually) */
        
        ArrayList<Punch> p2 = new ArrayList<>();

        /* Add Punches */
        p2.add(punchDAO.find(4716));
        p2.add(punchDAO.find(4811));
        p2.add(punchDAO.find(4813));
        p2.add(punchDAO.find(4847));

        /* Export Punch List #2 Contents to StringBuilder */
        
        for (Punch p : p2) {
            s2.append(p.printOriginal());
            s2.append("\n");
        }

        /* Compare Output Strings */
        
        assertEquals(s2.toString(), s1.toString());

    }

    @Test
    public void testFindPunchList2() {

        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();

        /* Create StringBuilders for Test Output */
        
        StringBuilder s1 = new StringBuilder();
        StringBuilder s2 = new StringBuilder();

        /* Create Timestamp and Badge Objects for Punch List */
        
        LocalDate ts = LocalDate.of(2018, Month.SEPTEMBER, 27);

        Badge b = badgeDAO.find("87176FD7");

        /* Retrieve Punch List #1 (created by DAO) */
        
        ArrayList<Punch> p1 = punchDAO.list(b, ts);

        /* Export Punch List #1 Contents to StringBuilder */
        
        for (Punch p : p1) {
            s1.append(p.printOriginal());
            s1.append("\n");
        }

        /* Create Punch List #2 (created manually) */
        
        ArrayList<Punch> p2 = new ArrayList<>();

        /* Add Punches */
        
        p2.add(punchDAO.find(6089));
        p2.add(punchDAO.find(6112));
        p2.add(punchDAO.find(6118));
        p2.add(punchDAO.find(6129));

        /* Export Punch List #2 Contents to StringBuilder */
        
        for (Punch p : p2) {
            s2.append(p.printOriginal());
            s2.append("\n");
        }

        /* Compare Output Strings */
        
        assertEquals(s2.toString(), s1.toString());

    }

    @Test
    public void testFindPunchList3() {

        BadgeDAO badgeDAO = daoFactory.getBadgeDAO();
        PunchDAO punchDAO = daoFactory.getPunchDAO();

        /* Create StringBuilders for Test Output */
        
        StringBuilder s1 = new StringBuilder();
        StringBuilder s2 = new StringBuilder();

        /* Create Timestamp and Badge Objects for Punch List */
        
        LocalDate ts = LocalDate.of(2018, Month.SEPTEMBER, 5);

        Badge b = badgeDAO.find("95497F63");

        /* Retrieve Punch List #1 (created by DAO) */
        
        ArrayList<Punch> p1 = punchDAO.list(b, ts);

        /* Export Punch List #1 Contents to StringBuilder */
        
        for (Punch p : p1) {
            s1.append(p.printOriginal());
            s1.append("\n");
        }

        /* Create Punch List #2 (created manually) */
        
        ArrayList<Punch> p2 = new ArrayList<>();

        /* Add Punches */
        p2.add(punchDAO.find(3463));
        p2.add(punchDAO.find(3482));

        /* Export Punch List #2 Contents to StringBuilder */
        
        for (Punch p : p2) {
            s2.append(p.printOriginal());
            s2.append("\n");
        }

        /* Compare Output Strings */
        
        assertEquals(s2.toString(), s1.toString());

    }

    @Test
    public void testFindPunchListShift1Weekday() {
        checkPunchList(3634);
    }

    @Test
    public void testFindPunchListShift1Weekend() {
        checkPunchList(1087);
    }

    @Test
    public void testFindPunchListShift2Weekday() {
        checkPunchList(4943);
    }

    private void checkPunchList(int punchid) {

        PunchDAO punchDAO = daoFactory.getPunchDAO();

        Punch p = punchDAO.find(punchid);
        Badge b = p.getBadge();
        LocalDate day = p.getOriginaltimestamp().toLocalDate();

        ArrayList<Punch> list = punchDAO.list(b, day);

        assertFalse(list.isEmpty());

        for (int i = 0; i < list.size(); i++) {

            Punch punch = list.get(i);
            LocalDate punchDay = punch.getOriginaltimestamp().toLocalDate();

            /* Same badge */
            assertEquals(b.getId(), punch.getBadge().getId());

            /* Ordered by timestamp */
            if (i > 0) {
                assertFalse(punch.getOriginaltimestamp()
                        .isBefore(list.get(i - 1).getOriginaltimestamp()));
            }

            /* Only the last punch may be from the next day, and only if it's an out punch */
            if (!punchDay.equals(day)) {
                assertEquals(list.size() - 1, i);
                assertEquals(day.plusDays(1), punchDay);
                assertTrue(punch.getPunchtype() == EventType.CLOCK_OUT
                        || punch.getPunchtype() == EventType.TIME_OUT);
            }
        }
    }

}
