(ns aoc.y2019.d11-test
  (:require [aoc.util :as u]
            [aoc.y2019.d11 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def input (u/input 2019 11))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      input 1785))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      input
                      (str "#..#...##..##..#......##.####.####.#..#..\n"
                           "#..#....#.#..#.#.......#....#.#....#..#..\n"
                           "####....#.#..#.#.......#...#..###..####..\n"
                           "#..#....#.####.#.......#..#...#....#..#..\n"
                           "#..#.#..#.#..#.#....#..#.#....#....#..#.>\n"
                           "#..#..##..#..#.####..##..####.#....#..#..\n")))
