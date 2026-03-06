1. Generate ssh key to be able to access [https://bitbucket.org/servicewhale-team/sw-livechat/src/shell\_scripts/](https://bitbucket.org/servicewhale-team/sw-livechat/src/shell_scripts/) via ssh (git@bitbucket.org:servicewhale-team/sw-livechat.git)

2. Run

   tmp="/tmp/agenthub\_install\_script.$$"; tarfile="/usr/local/bin/agenthub\_install\_script.tar"; \\  
   rm \-rf "$tmp" "$tarfile"; mkdir \-p "$tmp" /usr/local/bin && \\  
   git archive \--remote="git@bitbucket.org:servicewhale-team/sw-livechat.git" install\_script \> "$tarfile" && \\  
   tar \-xf "$tarfile" \-C "$tmp" && \\  
   installer="$(find "$tmp" \-type f \-name 'AGENT\_HUB\_INSTALL\_SHELL\_SCRIPTS' \-print \-quit)" && \\  
   \[ \-n "$installer" \] && mv \-f "$installer" /usr/local/bin/AGENT\_HUB\_INSTALL\_SHELL\_SCRIPTS && \\  
   rm \-f /usr/local/bin/README.md "$tarfile" && \\  
   chmod \+x /usr/local/bin/AGENT\_HUB\_INSTALL\_SHELL\_SCRIPTS && \\  
   rm \-rf "$tmp"

3. Run

   **AGENT\_HUB\_INSTALL\_SHELL\_SCRIPTS dev \<AGENT\_HUB\_FRONTEND\_URL\>**  
   OR  
   **AGENT\_HUB\_INSTALL\_SHELL\_SCRIPTS staging \<AGENT\_HUB\_FRONTEND\_URL\>**  
   OR  
   **AGENT\_HUB\_INSTALL\_SHELL\_SCRIPTS prod \<AGENT\_HUB\_FRONTEND\_URL\>**

4. Run 

   exec bash

5.   
   Run

   DEV\_TO\_TARGET\_CHATWOOT\_INSTALL

6. Open chatwoot at the front-end URL that was specified. Set up the SuperAdmin profile. Use a name such as "SW Admin"

7. Login as the account that was just created, go to profile settings, save the API key for the profile

8. Run

   echo \-e "\\nexport AGENT\_HUB\_SUPER\_ADMIN\_USER\_ID='1'\\nexport AGENT\_HUB\_SUPER\_ADMIN\_API\_KEY='abc123abc123'" \>\> \~/.bashrc   
   **Replace abc123abc123 in the command above with the API key from the profile**

9. Go to SuperAdmin console, create a new platform app with the title "Agent Hub Middleware", save the API key for the platform app

10. Run

    echo "export AGENT\_HUB\_PLATFORM\_API\_KEY='def456def456'" \>\> \~/.bashrc  
    **Replace def456def456 in the command above with the API key from the platform app that was just created**

11. Run

    echo "export AGENT\_HUB\_SW\_CORE\_WEBHOOK\_URL='http://servicewhale.com/agent-hub-webhook'" \>\> \~/.bashrc  
    **Replace http://servicewhale.com/agent-hub-webhook with the SW Core Agent Hub Webhook URL that corresponds to the target environment. For example, Prod Webhook URL for Prod Environment, etc.**

12. Run 

    source \~/.bashrc

13. Run 

    docker compose \-p root down && docker compose \-p root up \-d \--force-recreate

14. Run  
    crontab \-e

    Input this into the cron file:

    AGENT\_HUB\_ENV=\<dev, prod, staging, etc. whatever environment this is\>  
      
    0 5 \* \* \* /usr/local/bin/POSTGRES\_GIT\_BACKUP \>\> /var/log/postgres\_git\_backup.log 2\>&1  
      
15. To update Agent Hub with the version currently on dev, run

    DEV\_TO\_TARGET\_CHATWOOT\_UPDATE

    Notes: **DO NOT ever assign SuperAdmin privileges to another user without consulting an Agent Hub SW Admin.**