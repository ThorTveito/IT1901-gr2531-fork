# User Stories

This document contains user stories that guided the development of the Payback expense sharing application.

Note: The project UI has been migrated to React. These stories describe the users, flows and features the React app should have.

## Penny Price

I live in a collective with five other people. We have many joint expenses, and it often gets tricky keeping track of it all. Until now, we have had occasional meetings where we split the expenses afterwards, but we want an application to make it easier to settle up quickly. I usually buy toilet paper for the collective and this app would make the payback-process way more transparent and fast. Using Payback, I can create a new expense pool with my roommates and select it from my list of active pools to edit the expenses. From there, I can add toilet paper and choose which roommates to split the expense with. Easy as that!
![react_pen_1](docs/images/react_pen_1.png)
*Penny creates a pool for the roomates.*

![react_pen_2](docs/images/react_pen_2.png)
*After pressing "create pool" penny goes to the active pools page to view the new pool.*

![react_pen_3](docs/images/react_pen_3.png)
*Penny adds the toiletpaper expense and chooses who should split the purchase.*

![react_pen_4](docs/images/react_pen_4.png)
*The expense has been added.*

![react_pen_5](docs/images/react_pen_5.png)
*Penny settles the pool. And views the transactions.*

## Chad Buckworth Jr

Me and my buddies are regulars downtown. Unfortunately they keep "forgetting" their bank cards at home. Therefore, I often get stuck with the bill. They always say they will pay me back tomorrow, but the next day when the hangover hits it gets tricky remembering who owed what. To make sure they don't get no more free beers from me, I got this app. With Payback, I can easily add the most recent round of beers to the running expense pool, without having to worry about remembering anything tomorrow. I can tag who paid (me) and who participated. Tomorrow they will be in for a rude awakening!
![react_cha_1](docs/images/react_cha_1.png)
*Chad creates an expense pool for the night out.*

![react_cha_2](docs/images/react_cha_2.png)
*A few hours in Chad adds a new expense.*

![react_cha_3](docs/images/react_cha_3.png)
*Before closing the pool, he takes a look at the expenses.*

![react_cha_4](docs/images/react_cha_4.png)
*The time has come for Chad to get his money back.*

## Mo Neiman

I'm a revisor in a firm. My job is to keep an eye on internal spending in between colleagues and make sure everything is in order. The company is large, and as a result, the huge number of expenses makes this process quite chaotic. To clean it all up, I use Payback. With Payback, my colleagues easily document what they spend in a daily expense pool. This is made easy and foolproof with Payback, so they can do it all themselves. When they are done for the day they pay up, and once the bell rings 17:00, I am ready to settle the pool. This closes the pool and moves it to pool history. From there, I can easily audit and keep all company internal expenses in order!
![react_mo_1](docs/images/react_mo_1.png)
*The workday is nearly over and Mo takes a look at the daily expense pool. Part 1*

![react_mo_2](docs/images/react_mo_2.png)
*Part 2*

![react_mo_3](docs/images/react_mo_3.png)
*Mo settles the pool.*

![react_mo_4](docs/images/react_mo_4.png)
*Using the Pool History page, Mo can view this today's pool, as well as the earlier pools.*

![react_mo_5](docs/images/react_mo_5.png)
*The history page gives a clear and easy overview of the expenses in a pool.*

## Use Case Analysis

These user stories highlight key requirements that shaped the application design:

### Penny's Needs (Collective Living)

- **Real-time expense tracking** - Add expenses as they happen

- **Transparency** - Clear view of who owes what

- **Collaborative expense management** - Multiple people contributing

- **Ongoing settlement tracking** - Continuous expense sharing

### Chad's Needs (Social Group Expenses)

- **Accurate record keeping** - No forgotten expenses

- **Evidence generation** - Screenshots and proof of expenses

- **Simple settlement** - Clear "who owes whom" calculation

- **Social accountability** - Sharing expense records with friends
  
### Mo's Needs (Pool history auditing)

- **Informational active pools view** - See an easily readable list of the active pools

- **Quick settlement** - Quickly close a pool when everyone is ready
  
- **Dynamic pool states** - Automatically deactivate pools after settling

- **Clear pool history overview** - View the transaction history for closed pools, with easily accessible expenses, users, and transactions.

### Common Requirements

All users need:

- Easy expense entry and categorization

- Automatic settlement calculation

- Data persistence between sessions

- Clear visual representation of expenses and debts

- User-friendly interface for non-technical users
