(ns aoc.y2020.d03-test
  (:require [aoc.y2020.d03 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [resource-lines]]
            [clojure.test :refer [deftest is testing]]))

(def example-input
  ["..##......."
   "#...#...#.."
   ".#....#..#."
   "..#.#...#.#"
   ".#...##..#."
   "..#.##....."
   ".#.#.#....#"
   ".#........#"
   "#.##...#..."
   "#...##....#"
   ".#..#...#.#"])

(deftest part-1-test
  (testing "example input"
    (is (= 7 (part-1 example-input))))
  (testing "input file"
    (is (= 268 (part-1 (resource-lines "day-03.txt"))))))

(deftest part-2-test
  (testing "example input"
    (is (= 336 (part-2 example-input))))
  (testing "input file"
    (is (= 3093068400 (part-2 (resource-lines "day-03.txt"))))))
