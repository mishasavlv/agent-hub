these are scripts to be mounted into and then ran in docker containers.
set_account_feature_defaults_flags.rb changes the default features that an account has when creating it, to the ones we need for milestones 1 and 2

scripts will be mounted via docker-compose.yml volumes

command to execute set_account_feature_defaults_flags.r:

docker exec -it root-rails-1 sh -lc \
  "bundle exec rails runner scripts/set_account_feature_defaults_flags.rb"


will need to be part of chatwoot setup shell program (the migrate + deploy scripts)

also, will need to restart containers after changing the script to run it

