# User Stories

This document contains user stories that guided the development of the Payback expense sharing application.

Note: The project UI has been migrated to React. These stories describe the users, flows and features the React app should surface. Use them when implementing components and API hooks.

## Penny Price

I live in a collective with five other people. We have many joint expenses, and it often gets tricky keeping track of it all. For now we have meetings where we split the expenses after the fact, but we want an application to make it easier to make settlements in real time. I usually buy toilet paper for the collective and this app would make the payback-process way more transparent. Using Payback, I can create a new expense pool with my roommates and select it from my active pools to edit the expenses. From there, I can add toilet paper and choose which roommates to split the expense with. I can also mark when I've been paid back and see the pool move to history once settled.
![Create new pool](./docs/images/penny_create_pool.png)
![Add toilet paper expense](./docs/images/penny_add_expense.png)
![Expense added successfully](./docs/images/penny_add_expense2.png)
![Active pools view](./docs/images/penny_active_pools.png)

## Chad Buckworth Jr

Me and my buddies are regulars downtown. Unfortunately they keep "forgetting" their bank cards at home. Therefore, I often get stuck with the bill. They always say they will pay me back tomorrow, but the next day when the hangover hits it gets tricky remembering who owed what. To make sure they don't get no more free beers from me, I got this app. With Payback, I can easily add the most recent round of beers to the running expense pool, without having to worry about remembering anything tomorrow. I can tag who paid, who participated, and optionally attach a short note or receipt. When friends settle up, I see the pool balance decrease.
![Adding tequila round](./docs/images/chad_add_expense.png)
![Expense overview](./docs/images/chad_pools_overview.png)

## Mo Neiman

I am a revisor in a firm. My job is to take a look at all spending activity in between my colleagues, and make sure everything is as it should. Since the amount of expenses can make for a chaotic overview, i use Payback to clarify the process. To keep track of all the expenses, my colleagues document what they spend with daily expense pools using Payback. When they are done for the day they settle their expenses. This closes the pool and moves it to pool history. From there, I can easily audit and keep all company internal expenses in order!



TODO: GET IMAGES FOR THE "EXAMPLE FLOW" (and maybe describe it, image by image)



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
