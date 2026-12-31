package br.com.edson.purchaseflowapi.approval;

import br.com.edson.purchaseflowapi.approval.handler.ApprovalHandler;
import br.com.edson.purchaseflowapi.approval.handler.CEOApprovalHandler;
import br.com.edson.purchaseflowapi.approval.handler.DirectorApprovalHandler;
import br.com.edson.purchaseflowapi.approval.handler.ManagerApprovalHandler;
import br.com.edson.purchaseflowapi.approval.handler.SupervisorApprovalHandler;
import br.com.edson.purchaseflowapi.approval.strategy.CEOApprovalStrategy;
import br.com.edson.purchaseflowapi.approval.strategy.DirectorApprovalStrategy;
import br.com.edson.purchaseflowapi.approval.strategy.ManagerApprovalStrategy;
import br.com.edson.purchaseflowapi.approval.strategy.SupervisorApprovalStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApprovalChainConfig {

    @Bean
    public ApprovalHandler approvalChain() {
        return createChain();
    }

    public ApprovalHandler createChain() {
        SupervisorApprovalHandler supervisor = new SupervisorApprovalHandler(new SupervisorApprovalStrategy());
        ManagerApprovalHandler manager = new ManagerApprovalHandler(new ManagerApprovalStrategy());
        DirectorApprovalHandler director = new DirectorApprovalHandler(new DirectorApprovalStrategy());
        CEOApprovalHandler ceo = new CEOApprovalHandler(new CEOApprovalStrategy());

        supervisor.setNext(manager);
        manager.setNext(director);
        director.setNext(ceo);

        return supervisor;
    }
}
