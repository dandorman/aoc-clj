(ns aoc.y2019.d05-test
  (:require [aoc.util :as u]
            [aoc.y2019.d05 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def input (u/input 2019 5))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      input 7988899))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      input 13758663))
