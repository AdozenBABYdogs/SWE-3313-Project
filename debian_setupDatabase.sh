#!/bin/bash
# Author: Donovan Cunningham
# File: MySQL Database Setup
# Description: Initial setup for mysql on debian based system
# Course: SWE-3313

echo "Sudo is required for SQL setup on Debian system"

if [[ "$EUID" = 0 ]]; then
    echo "(1) already root"
else
    sudo -k # make sure to ask for password on next sudo ✱
    if sudo true; then
        echo "(2) correct password"
    else
        echo "(3) wrong password"
        exit 1
    fi
fi

sqlInstalled=$(sudo dpkg -l | grep -c mysql-client)

if [ $sqlInstalled > 2 ]; then
    echo "Package mysql is installed, continue setup? (Y/n)" 
    read confirm
    if [ $confirm = "y" ] || [ $confirm = "Y" ];
    then
        cat databaseSetup.sql | sudo mysql #very sophisticated database password I know
        sudo echo "bind-address = 0.0.0.0" >> /etc/mysql/mysql.conf.d/mysql.cnf
        sudo ufw allow from any to any port 3306 proto tcp
        sudo systemctl restart mysql.service

    fi
    echo "SQL Server Setup Finished"
else
    echo "Package mysql is not installed, please install mysql before continuing installation is NOT installed!"
fi