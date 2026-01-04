package com.example.eventsourcingbp.commands.aggregates;

import com.example.eventsourcingbp.commonapi.commands.CreateAccountCommand;
import com.example.eventsourcingbp.commonapi.commands.CreditAccountCommand;
import com.example.eventsourcingbp.commonapi.commands.DebitAccountCommand;
import com.example.eventsourcingbp.commonapi.enums.AccountStatus;
import com.example.eventsourcingbp.commonapi.events.AccountCreatedEvent;
import com.example.eventsourcingbp.commonapi.events.AccountCreditedEvent;
import com.example.eventsourcingbp.commonapi.events.AccountDebitedEvent;
import com.example.eventsourcingbp.commonapi.exceptions.NegativeInitialBalanceException;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@Slf4j
public class AccountAggregate {
    @AggregateIdentifier
    private String accountId;
    private String currency;
    private double balance;
    private AccountStatus status;

    public AccountAggregate(){
        // required by AXON
    }
    @CommandHandler
    public AccountAggregate(CreateAccountCommand command){
        log.info("CreateAccountCommand received");
        if(command.getInitialBalance()<0) throw new NegativeInitialBalanceException("Negative balance");
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getId(),
                command.getCurrency(),
                command.getInitialBalance(),
                AccountStatus.CREATED
        ));
    }
    @EventSourcingHandler
    public void on(AccountCreatedEvent event){
        log.info("AccountCreatedEvent sourced");
        this.accountId=event.getId();
        this.balance=event.getBalance();
        this.status=event.getStatus();
        this.currency=event.getCurrency();
    }
    @CommandHandler
    public void handle(CreditAccountCommand command){
        log.info("CreditAccountCommand received");
        if(command.getAmount()<0) throw new NegativeInitialBalanceException("Negative Amount");
        AggregateLifecycle.apply(new AccountCreditedEvent(
                command.getId(),
                command.getCurrency(),
                command.getAmount()
        ));
    }
    @EventSourcingHandler
    public void on(AccountCreditedEvent event){
        log.info("AccountCreditedEvent sourced");
        this.balance+=event.getAmount();
    }
    @CommandHandler
    public void handle(DebitAccountCommand command){
        log.info("DebitAccountCommand received");
        if(command.getAmount()<0) throw new NegativeInitialBalanceException("Negative Amount");
        if(command.getAmount()>this.balance) throw new RuntimeException("Balance insufficient Exception");
        AggregateLifecycle.apply(new AccountDebitedEvent(
                command.getId(),
                command.getCurrency(),
                command.getAmount()
        ));
    }
    @EventSourcingHandler
    public void on(AccountDebitedEvent event){
        log.info("AccountDebitedEvent sourced");
        this.balance-=event.getAmount();
    }

}



