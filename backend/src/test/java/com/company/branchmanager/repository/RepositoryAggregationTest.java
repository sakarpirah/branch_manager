package com.company.branchmanager.repository;

import com.company.branchmanager.IntegrationTestSupport;
import com.company.branchmanager.entity.Client;
import com.company.branchmanager.repository.projection.ClientSalesView;
import com.company.branchmanager.repository.projection.EmployeeSalesView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * DATABASE tests: verify the repositories (especially the aggregation queries)
 * against the seeded H2 data. These numbers are derived by hand from data.sql.
 */
class RepositoryAggregationTest extends IntegrationTestSupport {

    @Autowired
    private WorksWithRepository worksWithRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void totalCompanySales_sumsEveryRow() {
        // 55000+267000+22500+5000+12000+33000+26000+15000+130000
        assertThat(worksWithRepository.totalCompanySales()).isEqualTo(565500L);
    }

    @Test
    void totalSalesForBranch_scranton() {
        assertThat(worksWithRepository.totalSalesForBranch(2)).isEqualTo(500000L);
    }

    @Test
    void totalSalesForEmployee_stanley() {
        assertThat(worksWithRepository.totalSalesForEmployee(105)).isEqualTo(218000L);
    }

    @Test
    void salesByEmployeeForBranch_topPerformerIsMichael() {
        List<EmployeeSalesView> rows =
                worksWithRepository.salesByEmployeeForBranch(2);

        assertThat(rows).isNotEmpty();
        // Ordered highest first -> Michael Scott (282000) leads Stanley (218000).
        assertThat(rows.get(0).getEmployeeName()).isEqualTo("Michael Scott");
        assertThat(rows.get(0).getTotalSales()).isEqualTo(282000L);
    }

    @Test
    void salesByClientForBranch_ordersByRevenueDesc() {
        List<ClientSalesView> rows = worksWithRepository.salesByClientForBranch(2);

        assertThat(rows).isNotEmpty();
        assertThat(rows.get(0).getTotalSales()).isEqualTo(267000L); // Lackawana Country
    }

    @Test
    void findClientsForEmployee_returnsOnlyLinkedClients() {
        List<Client> clients = clientRepository.findClientsForEmployee(105);
        // Stanley works with clients 400, 404 and 406.
        assertThat(clients).extracting(Client::getClientId)
                .containsExactlyInAnyOrder(400, 404, 406);
    }

    @Test
    void countByBranchId_matchesSeededData() {
        // Scranton (branch 2) seeded employees: 102, 103, 104, 105.
        assertThat(employeeRepository.countByBranchId(2)).isEqualTo(4L);
    }
}
