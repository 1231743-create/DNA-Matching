# Forensic DNA Matching System

## Project Overview
A Java-based application developed to compare crime scene DNA sequences with suspect DNA samples and identify potential matches based on sequence similarity.

## Algorithms Used
- **Longest Common Subsequence (LCS):** Used to find the longest common subsequence between the crime scene DNA and each suspect's DNA sequence.
- **Dynamic Programming:** Used to efficiently calculate the LCS.
- **Similarity Calculation:** Calculates the similarity percentage based on the LCS length and the lengths of the two DNA sequences.
- **Suspect Ranking:** Ranks suspects according to their DNA similarity percentages.

## Technologies Used
- Java
- Dynamic Programming
- Data Structures

## DNA Sequence Format
DNA sequences consist of four characters:
- A – Adenine
- C – Cytosine
- G – Guanine
- T – Thymine

## Project Purpose
This project was developed as part of an Algorithms course to apply Dynamic Programming and algorithm analysis concepts to a practical DNA matching problem.
