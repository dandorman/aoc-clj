(ns aoc.y2022.d16-test
  (:require [aoc.util :as u]
            [aoc.y2022.d16 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 16 "example"))

(def input (u/input 2022 16))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 1651
                      input 2059))

#_(deftest part-2-test
    (are [input output] (= output (part-2 input))
                        example-input 0
                        input 0))
