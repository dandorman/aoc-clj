(ns aoc.y2019.d09-test
  (:require [aoc.util :as u]
            [aoc.y2019.d09 :refer [part-1 part-2]]
            [aoc.y2019.intcode :as intcode]
            [clojure.test :refer [are deftest is]]))

(def input (u/input 2019 9))

(deftest part-1-test
  (is (= 3507134798 (intcode/output (intcode/parse-input input) :input 1))))

(deftest part-2-test
  (is (= 84513 (intcode/output (intcode/parse-input input) :input 2))))
